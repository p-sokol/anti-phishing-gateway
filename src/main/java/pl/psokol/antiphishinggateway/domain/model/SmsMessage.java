package pl.psokol.antiphishinggateway.domain.model;

public record SmsMessage(String sender, String recipient, String message) {
}
