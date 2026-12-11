package ma.forsati.contracts;

import jakarta.validation.constraints.*;
import java.time.*;

/** Canonical v1 source facts only. Unknown values remain null. */
public record JobInput(
    @NotBlank @Size(max = 80) String sourceId,
    @NotBlank @Size(max = 200) String sourceRecordId,
    @NotBlank @Size(max = 2000) String originalUrl,
    @NotBlank @Size(max = 2000) String canonicalUrl,
    @NotBlank @Size(max = 300) String title,
    @Size(max = 300) String company,
    @Size(max = 100000) String description,
    @Pattern(regexp = "(?i)MA") String country,
    @Size(max = 120) String city,
    @Size(max = 120) String region,
    @Size(max = 80) String opportunityType,
    @Size(max = 80) String contractType,
    @Size(max = 80) String workplace,
    @Size(max = 200) String sourceDomain,
    @Size(max = 1000) String experience,
    @Size(max = 1000) String education,
    LocalDate publicationDate,
    LocalDate deadline,
    Instant collectedAt) {}
