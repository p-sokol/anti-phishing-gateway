package pl.psokol.antiphishinggateway.domain.model;

public record SmsMessage(String sender, String receiver, String message) {
}
