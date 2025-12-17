package pl.psokol.antiphishinggateway.mock.api;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.psokol.antiphishinggateway.domain.model.SmsMessage;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("${api-prefix}/sms")
//@EmbeddedKafka(partitions = 1, ports = {0})
public class SmsMessageController {

    private final KafkaTemplate<String, SmsMessage> kafkaTemplate;
    @Value("${app.kafka.source-topic}")
    private String sourceTopic;

    @PostMapping("/post")
    public void postSmsMessage(@RequestBody SmsMessage smsMessage) {
        log.info("Posting smsMessage to the sms topic={}", sourceTopic);
        kafkaTemplate.send(sourceTopic, smsMessage.recipient(),  smsMessage);
    }
}
