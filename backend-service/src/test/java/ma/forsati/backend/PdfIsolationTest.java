package ma.forsati.backend;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.encryption.*;
import org.apache.pdfbox.pdmodel.font.*;
import org.junit.jupiter.api.Test;

class PdfIsolationTest {
  private static byte[] pdf(int pages, boolean encrypted, String text) throws Exception {
    try (var document = new PDDocument();
        var bytes = new ByteArrayOutputStream()) {
      for (int i = 0; i < pages; i++) document.addPage(new PDPage());
      if (text != null)
        for (int page = 0; page < pages && page * 4000 < text.length(); page++) {
          try (var content = new PDPageContentStream(document, document.getPage(page))) {
            content.beginText();
            content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
            content.newLineAtOffset(40, 700);
            content.setLeading(16);
            for (int offset = page * 4000;
                offset < Math.min(text.length(), (page + 1) * 4000);
                offset += 100) {
              content.showText(text.substring(offset, Math.min(offset + 100, text.length())));
              content.newLine();
            }
            content.endText();
          }
        }
      if (encrypted)
        document.protect(
            new StandardProtectionPolicy(
                "synthetic-owner", "synthetic-user", new AccessPermission()));
      document.save(bytes);
      return bytes.toByteArray();
    }
  }

  @Test
  void separateJvmExtractsOnlyTextAndHandlesBlankScans() throws Exception {
    assertEquals(
        "Java SQL Docker", PdfTextExtractor.extract(pdf(1, false, "Java SQL Docker")).trim());
    assertTrue(PdfTextExtractor.extract(pdf(1, false, null)).isBlank());
  }

  @Test
  void childRejectsEncryptedAndExcessivePageDocuments() throws Exception {
    byte[] encrypted = pdf(1, true, null), pages = pdf(31, false, null);
    assertThrows(IllegalArgumentException.class, () -> PdfTextExtractor.extract(encrypted));
    assertThrows(IllegalArgumentException.class, () -> PdfTextExtractor.extract(pages));
    assertThrows(
        IllegalArgumentException.class,
        () -> PdfTextExtractor.extract("%PDF-invalid".getBytes(StandardCharsets.US_ASCII)));
  }

  @Test
  void extractionOutputIsBoundedBeforeReturningToBackend() throws Exception {
    byte[] oversized = pdf(28, false, "Java ".repeat(22400));
    assertThrows(IllegalArgumentException.class, () -> PdfTextExtractor.extract(oversized));
  }
}
