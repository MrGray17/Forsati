package ma.forsati.backend;

import jakarta.validation.constraints.*;
import java.util.*;

public record ProfileData(
    @Size(max = 30) List<@Size(max = 100) String> skills,
    @Size(max = 20) List<@Size(max = 120) String> cities,
    @Size(max = 20) List<@Size(max = 100) String> domains,
    @Size(max = 10) List<@Size(max = 80) String> opportunityTypes,
    @Size(max = 5000) String education,
    @Size(max = 5000) String experience,
    @Size(max = 5000) String projects,
    @Min(0) @Max(60) Integer yearsExperience) {
  public ProfileData {
    skills = skills == null ? List.of() : List.copyOf(skills);
    cities = cities == null ? List.of() : List.copyOf(cities);
    domains = domains == null ? List.of() : List.copyOf(domains);
    opportunityTypes = opportunityTypes == null ? List.of() : List.copyOf(opportunityTypes);
  }
}
