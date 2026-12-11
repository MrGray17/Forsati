package ma.forsati.backend;

import java.time.Instant;
import java.util.UUID;
import ma.forsati.contracts.*;

public record JobView(
    UUID id,
    JobInput facts,
    int revision,
    String status,
    String classificationStatus,
    Prediction prediction,
    Instant firstCollectedAt,
    Instant lastObservedAt) {}
