package pl.psokol.antiphishinggateway.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.psokol.antiphishinggateway.domain.model.SmsMessage;

@Component
@RequiredArgsConstructor
public class SmsVerificationService {
    private final RegistrationSmsHandler registrationSmsHandler;
    private final UrlVerificationSmsHandler urlVerificationSmsHandler;
    private final ForwardingSmsHandler forwardingSmsHandler;

    @PostConstruct
    private void init() {
        registrationSmsHandler.setNext(urlVerificationSmsHandler);
        urlVerificationSmsHandler.setNext(forwardingSmsHandler);
    }

    public void verifySms(SmsMessage smsMessage) {
        registrationSmsHandler.handle(smsMessage);
    }

}
