package ma.forsati.ml;

import java.text.Normalizer;
import java.util.*;
import java.util.regex.Pattern;

public final class TextProcessor {
  private static final Set<String> STOP =
      Set.of(
          "les", "des", "une", "pour", "avec", "dans", "sur", "the", "and", "with", "for", "this",
          "that", "من", "في", "على", "et", "de", "le", "la", "un", "du", "au");
  private static final Pattern TOKEN =
      Pattern.compile("[\\p{L}\\p{N}]+(?:[+#.][\\p{L}\\p{N}+#]*)*");

  public String normalize(String text) {
    return Normalizer.normalize(Objects.requireNonNullElse(text, ""), Normalizer.Form.NFKC)
        .toLowerCase(Locale.ROOT)
        .replaceAll("[\\u064B-\\u065F\\u0670]", "")
        .replaceAll("[إأآ]", "ا");
  }

  public String process(String text) {
    var m = TOKEN.matcher(normalize(text));
    var out = new ArrayList<String>();
    while (m.find()) {
      String t = m.group();
      if (!STOP.contains(t) && t.length() > 1) out.add(t);
    }
    return String.join(" ", out);
  }
}
