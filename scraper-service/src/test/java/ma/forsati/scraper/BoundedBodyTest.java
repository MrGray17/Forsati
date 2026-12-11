package ma.forsati.scraper;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.ByteBuffer;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;

class BoundedBodyTest {
  static class Subscription implements java.util.concurrent.Flow.Subscription {
    volatile boolean cancelled;
    long requested;

    public void request(long n) {
      requested += n;
    }

    public void cancel() {
      cancelled = true;
    }
  }

  @Test
  void assemblesBoundedChunks() throws Exception {
    var body = new BoundedBodySubscriber(6, Duration.ofSeconds(1));
    var subscription = new Subscription();
    body.onSubscribe(subscription);
    body.onNext(List.of(ByteBuffer.wrap(new byte[] {1, 2}), ByteBuffer.wrap(new byte[] {3})));
    body.onComplete();
    assertArrayEquals(new byte[] {1, 2, 3}, body.getBody().toCompletableFuture().get());
    assertFalse(subscription.cancelled);
    assertEquals(2, subscription.requested);
  }

  @Test
  void oversizeCancelsInsteadOfBuffering() throws Exception {
    var body = new BoundedBodySubscriber(2, Duration.ofSeconds(1));
    var subscription = new Subscription();
    body.onSubscribe(subscription);
    body.onNext(List.of(ByteBuffer.wrap(new byte[] {1, 2, 3})));
    assertThrows(ExecutionException.class, () -> body.getBody().toCompletableFuture().get());
    assertTrue(subscription.cancelled);
  }

  @Test
  void stalledBodyTimesOutAndCancels() {
    var body = new BoundedBodySubscriber(100, Duration.ofMillis(30));
    var subscription = new Subscription();
    body.onSubscribe(subscription);
    var error =
        assertThrows(
            ExecutionException.class,
            () -> body.getBody().toCompletableFuture().get(2, TimeUnit.SECONDS));
    assertInstanceOf(TimeoutException.class, error.getCause());
    // CompletableFuture completion callbacks execute before the dependent stage completes.
    assertTrue(subscription.cancelled);
  }
}
