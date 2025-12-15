package pl.psokol.antiphishinggateway.service;

import pl.psokol.antiphishinggateway.domain.model.SmsMessage;

public interface SmsHandler {
    void setNext(SmsHandler smsHandler);

    void handle(SmsMessage smsMessage);
}
