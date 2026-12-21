package ma.forsati.scraper;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class RobotsRulesTest {
  @Test
  void cihPublicPathsAndPrivateExtranetAreSeparated() {
    String robots =
        "User-agent: *\n"
            + "Allow: /front-offres.html\n"
            + "Allow: /*_offre-emploi-*\n"
            + "Disallow: /extranet-*\n"
            + "Disallow: /";
    assertTrue(RobotsRules.allows(robots, "ForsatiAcademic/1.0", "/front-offres.html?page=1"));
    assertTrue(RobotsRules.allows(robots, "ForsatiAcademic/1.0", "/123_offre-emploi-test.html"));
    assertFalse(RobotsRules.allows(robots, "ForsatiAcademic/1.0", "/extranet-candidat.html"));
    assertFalse(RobotsRules.allows(robots, "ForsatiAcademic/1.0", "/unlisted.html"));
  }

  @Test
  void specificAgentRestrictionsOverrideWildcardAllowance() {
    String robots = "User-agent: *\nAllow: /\nUser-agent: ForsatiAcademic\nDisallow: /";
    assertFalse(RobotsRules.allows(robots, "ForsatiAcademic/1.0", "/jobs"));
    assertTrue(RobotsRules.allows(robots, "OtherBot", "/jobs"));
  }

  @Test
  void longestPathAndAllowTieAndEndAnchorWork() {
    String robots =
        "User-agent: *\n"
            + "Disallow: /\n"
            + "Allow: /jobs\n"
            + "Disallow: /jobs/private\n"
            + "Disallow: /jobs\n"
            + "Allow: /only$";
    assertTrue(RobotsRules.allows(robots, "ForsatiAcademic", "/jobs?page=1"));
    assertFalse(RobotsRules.allows(robots, "ForsatiAcademic", "/jobs/private"));
    assertTrue(RobotsRules.allows(robots, "ForsatiAcademic", "/only"));
    assertFalse(RobotsRules.allows(robots, "ForsatiAcademic", "/only/more"));
  }

  @Test
  void htmlPolicyIsRejectedAndValidEmptyFileHasNoRestrictions() {
    assertFalse(RobotsRules.allows("<html>Error</html>", "ForsatiAcademic", "/jobs"));
    assertTrue(RobotsRules.allows("", "ForsatiAcademic", "/jobs"));
    assertTrue(
        RobotsRules.allows(
            "User-agent: ForsatiAcademic\nDisallow:\nUser-agent: Other\nDisallow: /",
            "ForsatiAcademic",
            "/jobs"));
  }
}
