package ma.forsati.backend;

import java.io.*;
import java.nio.charset.StandardCharsets;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;

/** Child-process entry point. No logging, network calls or retained input files. */
public final class PdfTextWorker {
  public static void main(String[] args) {
    try {
      byte[] bytes = System.in.readNBytes(5 * 1024 * 1024 + 1);
      if (bytes.length > 5 * 1024 * 1024
          || bytes.length < 5
          || !new String(bytes, 0, 5, StandardCharsets.US_ASCII).equals("%PDF-"))
        throw new IllegalArgumentException();
      try (var document = Loader.loadPDF(bytes)) {
        if (document.isEncrypted() || document.getNumberOfPages() > 30)
          throw new IllegalArgumentException();
        StringBuilder text = new StringBuilder();
        Writer bounded =
            new Writer() {
              @Override
              public void write(char[] value, int offset, int length) {
                if (text.length() + length > 100000) throw new IllegalArgumentException();
                text.append(value, offset, length);
              }

              @Override
              public void flush() {}

              @Override
              public void close() {}
            };
        new PDFTextStripper().writeText(document, bounded);
        System.out.write(text.toString().getBytes(StandardCharsets.UTF_8));
        System.out.flush();
      }
    } catch (Exception invalid) {
      System.exit(2);
    }
  }
}
