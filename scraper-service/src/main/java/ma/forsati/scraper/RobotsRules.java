package ma.forsati.scraper;

import java.util.*;
import java.util.regex.Pattern;

/** Conservative robots matching: most specific agent and longest matching path, allow wins ties. */
public final class RobotsRules {
  private record Rule(boolean allow, String path) {}

  private record Group(List<String> agents, List<Rule> rules) {}

  public static boolean allows(String body, String userAgent, String target) {
    // A successfully fetched empty robots file has no rules (RFC 9309). HTTP failures fail in
    // SafeHttp.
    if (body.isBlank()) return true;
    List<Group> groups = new ArrayList<>();
    List<String> agents = new ArrayList<>();
    List<Rule> rules = new ArrayList<>();
    boolean hadDirective = false;
    for (String line : body.split("\\R")) {
      line = line.split("#", 2)[0].strip();
      int colon = line.indexOf(':');
      if (colon < 0) continue;
      String key = line.substring(0, colon).strip().toLowerCase(Locale.ROOT);
      String value = line.substring(colon + 1).strip();
      if (key.equals("user-agent")) {
        if (hadDirective) {
          groups.add(new Group(List.copyOf(agents), List.copyOf(rules)));
          agents.clear();
          rules.clear();
          hadDirective = false;
        }
        agents.add(value.toLowerCase(Locale.ROOT));
      } else if (!agents.isEmpty() && (key.equals("allow") || key.equals("disallow"))) {
        hadDirective = true;
        if (!value.isEmpty()) rules.add(new Rule(key.equals("allow"), value));
      }
    }
    if (!agents.isEmpty()) groups.add(new Group(agents, rules));
    if (groups.isEmpty()) return false;
    String agent = userAgent.toLowerCase(Locale.ROOT);
    int bestAgent = -1;
    for (Group group : groups)
      for (String candidate : group.agents())
        if (candidate.equals("*") || agent.contains(candidate))
          bestAgent = Math.max(bestAgent, candidate.equals("*") ? 0 : candidate.length());
    int longest = -1;
    boolean allowed = true;
    for (Group group : groups) {
      final int selected = bestAgent;
      if (group.agents().stream()
          .noneMatch(a -> (a.equals("*") ? 0 : agent.contains(a) ? a.length() : -2) == selected))
        continue;
      for (Rule rule : group.rules()) {
        StringBuilder regex = new StringBuilder("^");
        String path = rule.path();
        for (int i = 0; i < path.length(); i++) {
          char c = path.charAt(i);
          if (c == '*') regex.append(".*");
          else if (c == '$' && i == path.length() - 1) regex.append('$');
          else regex.append(Pattern.quote(String.valueOf(c)));
        }
        int length = path.replace("*", "").replace("$", "").length();
        if (Pattern.compile(regex.toString()).matcher(target).find() && length >= longest) {
          allowed = length == longest ? allowed || rule.allow() : rule.allow();
          longest = length;
        }
      }
    }
    return allowed;
  }

  private RobotsRules() {}
}
