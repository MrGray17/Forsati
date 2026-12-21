package ma.forsati.backend;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.concurrent.*;

/** Bounded PDF parsing in a separate JVM; raw input and child stderr are never logged. */
final class PdfTextExtractor {
  private static final Semaphore SLOTS = new Semaphore(2);

  static String extract(byte[] input) throws Exception {
    if (!SLOTS.tryAcquire()) throw new IllegalStateException("PDF_REVIEW_BUSY");
    Process process = null;
    try (var readers = Executors.newVirtualThreadPerTaskExecutor()) {
      String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
      String classpath = System.getenv("PDF_WORKER_CLASSPATH");
      if (classpath == null || classpath.isBlank())
        classpath = System.getProperty("java.class.path");
      var builder =
          new ProcessBuilder(
                  java,
                  "-Xmx96m",
                  "-Xss512k",
                  "-XX:ActiveProcessorCount=1",
                  "-cp",
                  classpath,
                  PdfTextWorker.class.getName())
              .redirectError(ProcessBuilder.Redirect.DISCARD);
      builder.environment().clear();
      String systemRoot = System.getenv("SystemRoot");
      if (systemRoot != null) builder.environment().put("SystemRoot", systemRoot);
      process = builder.start();
      Process child = process;
      Future<byte[]> output = readers.submit(() -> child.getInputStream().readNBytes(400001));
      Future<?> send =
          readers.submit(
              () -> {
                try (var stream = child.getOutputStream()) {
                  stream.write(input);
                }
                return null;
              });
      try {
        if (!child.waitFor(10, TimeUnit.SECONDS)) throw new TimeoutException("PDF_REVIEW_TIMEOUT");
        send.get(1, TimeUnit.SECONDS);
        byte[] bytes = output.get(1, TimeUnit.SECONDS);
        if (child.exitValue() == 2)
          throw new IllegalArgumentException("Invalid or unsupported PDF");
        if (child.exitValue() != 0 || bytes.length > 400000)
          throw new IllegalStateException("PDF_REVIEW_UNAVAILABLE");
        return new String(bytes, StandardCharsets.UTF_8);
      } finally {
        child.destroyForcibly();
        child.getInputStream().close();
        child.getOutputStream().close();
      }
    } finally {
      if (process != null && process.isAlive()) process.destroyForcibly();
      SLOTS.release();
    }
  }
}
