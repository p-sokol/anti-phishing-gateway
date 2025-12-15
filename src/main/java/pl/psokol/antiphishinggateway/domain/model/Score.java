package pl.psokol.antiphishinggateway.domain.model;

public record Score(ThreatType threatType, ConfidenceLevel confidenceLevel) {
}
