package pl.psokol.antiphishinggateway.config;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.*;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import pl.psokol.antiphishinggateway.domain.model.SmsMessage;

import java.util.HashMap;
import java.util.Map;


@Configuration
public class EmbeddedKafkaConfig {

    @Bean
    public EmbeddedKafkaBroker broker() {
        var broker = new org.springframework.kafka.test.EmbeddedKafkaKraftBroker(1, 1, "sms-source", "filtered-sms-sink")
                .kafkaPorts(0)
                .brokerListProperty("spring.kafka.bootstrap-servers");

        try {
            broker.afterPropertiesSet();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return broker;
    }

    @Bean
    public ConsumerFactory<Object, Object> consumerFactory(EmbeddedKafkaBroker broker) {
        // Pobieramy domyślne ustawienia i podmieniamy w nich adres na ten wylosowany przez broker
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, broker.getBrokersAsString());
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        props.put(JsonDeserializer.TRUSTED_PACKAGES, "pl.psokol.*");
        return new DefaultKafkaConsumerFactory<>(props);
    }

    @Bean
    public KafkaTemplate<String, SmsMessage> kafkaTemplate(EmbeddedKafkaBroker broker) {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, broker.getBrokersAsString());
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);

        ProducerFactory<String, SmsMessage> pf = new DefaultKafkaProducerFactory<>(props);
        return new KafkaTemplate<>( pf);
    }


}
