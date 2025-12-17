package pl.psokol.antiphishinggateway.service;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import pl.psokol.antiphishinggateway.domain.model.SmsMessage;

@Slf4j
@Component
@AllArgsConstructor
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class ForwardingSmsHandler implements SmsHandler {

    @Getter
    private SmsHandler next;
    private final KafkaTemplate<String, SmsMessage> kafkaTemplate;
    @Value("${app.kafka.filtered-topic}")
    private String filterredTopic;

    @Override
    public void setNext(SmsHandler smsHandler) { this.next = smsHandler; }

    @Override
    public void handle(SmsMessage smsMessage){
        log.info("ForwardingHandler received SMS: {} message to the {}",  smsMessage, filterredTopic);
        kafkaTemplate.send(filterredTopic, smsMessage.recipient(), smsMessage);
        if (next != null) {next.handle(smsMessage);}
    }
}
