package pl.psokol.antiphishinggateway.kafka;

import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.protocol.types.Field;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import pl.psokol.antiphishinggateway.domain.model.SmsMessage;
import pl.psokol.antiphishinggateway.domain.repository.LinkRepository;

@Slf4j
@Component
@RequiredArgsConstructor
public class SmsConsumer {
//    private final SmsVerificationService smsVerificationService;

//@KafkaListener(topics = "${spring.kafka.source-topic}", groupId = "${spring.kafka.group-id}")
//public void listen(SmsMessage smsMessage) { smsVerificationService.verifySms(smsMessage); }
}
