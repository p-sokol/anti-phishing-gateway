package pl.psokol.antiphishinggateway.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.test.EmbeddedKafkaBroker;


@Configuration
public class EmbeddedKafkaConfig {

//    @Bean
//    public EmbeddedKafkaBroker broker() {
//        // Drugi parametr 'true' oznacza uruchomienie w trybie KRaft
//        EmbeddedKafkaBroker broker = new EmbeddedKafkaBroker(1, true)
//                .kafkaPorts(9092)
//                .brokerListProperty("spring.kafka.bootstrap-servers");
//
//        broker.addTopics("sms-source", "filtered-sms-sink");
//
//        try {
//            broker.afterPropertiesSet();
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//        return broker;
//    }
//
//    @Bean
//    public NewTopic sourceTopic() {
//        return TopicBuilder.name("sms-source").partitions(1).replicas(1).build();
//    }
//
//    @Bean
//    public NewTopic sinkTopic() {
//        return TopicBuilder.name("filtered-sms-sink").partitions(1).replicas(1).build();
//    }
}
