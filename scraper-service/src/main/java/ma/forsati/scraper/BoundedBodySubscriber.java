package ma.forsati.scraper;

import java.io.*;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.Flow.Subscription;

/** Cancels oversized or stalled bodies, including responses that send headers then stop. */
final class BoundedBodySubscriber implements HttpResponse.BodySubscriber<byte[]> {
  private final int maximum;
  private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
  private final CompletableFuture<byte[]> body = new CompletableFuture<>();
  private final CompletionStage<byte[]> completed;
  private volatile Subscription subscription;

  BoundedBodySubscriber(int maximum, Duration timeout) {
    this.maximum = maximum;
    completed =
        body.orTimeout(timeout.toMillis(), TimeUnit.MILLISECONDS)
            .whenComplete(
                (value, error) -> {
                  if (error != null && subscription != null) subscription.cancel();
                });
  }

  @Override
  public CompletionStage<byte[]> getBody() {
    return completed;
  }

  @Override
  public void onSubscribe(Subscription value) {
    subscription = value;
    if (body.isDone()) value.cancel();
    else value.request(1);
  }

  @Override
  public void onNext(List<ByteBuffer> chunks) {
    if (body.isDone()) return;
    for (ByteBuffer chunk : chunks) {
      if ((long) bytes.size() + chunk.remaining() > maximum) {
        body.completeExceptionally(new IOException("Response exceeds configured limit"));
        return;
      }
      byte[] part = new byte[chunk.remaining()];
      chunk.get(part);
      bytes.writeBytes(part);
    }
    subscription.request(1);
  }

  @Override
  public void onError(Throwable error) {
    body.completeExceptionally(error);
  }

  @Override
  public void onComplete() {
    body.complete(bytes.toByteArray());
  }
}
