package pl.psokol.antiphishinggateway.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import pl.psokol.antiphishinggateway.domain.model.SmsMessage;
import pl.psokol.antiphishinggateway.service.SmsVerificationService;

@Slf4j
@Component
@RequiredArgsConstructor
public class SmsConsumer {
    private final SmsVerificationService smsVerificationService;

    @KafkaListener(
            topics = "${app.kafka.source-topic}",
            groupId = "${app.kafka.group-id}"
    )
    public void listen(SmsMessage smsMessage) { smsVerificationService.verifySms(smsMessage); }
}
