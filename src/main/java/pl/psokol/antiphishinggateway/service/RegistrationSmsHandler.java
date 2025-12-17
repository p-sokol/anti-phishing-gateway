package pl.psokol.antiphishinggateway.service;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import pl.psokol.antiphishinggateway.domain.entity.SubscriptionEntity;
import pl.psokol.antiphishinggateway.domain.model.SmsMessage;
import pl.psokol.antiphishinggateway.domain.repository.SubscriptionRepository;

import java.time.LocalDateTime;

@Slf4j
@Component
@AllArgsConstructor
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class RegistrationSmsHandler implements SmsHandler {
    private final SubscriptionRepository repository;
    @Getter
    private SmsHandler next;

    @Value("${registration.phone-number}")
    private String registrationNumber;
    @Value("${registration.register-message}")
    private String registerMessage;
    @Value("${registration.unregister-message}")
    private String unregisterMessage;

    @Override
    public void setNext(SmsHandler smsHandler) {next = smsHandler;}

    @Override
    public void handle(SmsMessage smsMessage) {
        var sender = smsMessage.sender().trim();
        var recipient = smsMessage.recipient().trim();
        var message = smsMessage.message().trim();

        if (!recipient.equals(registrationNumber)) {
            if (next != null) next.handle(smsMessage);
            return;
        }
        switch(message) {
            case String m when m.equals(registerMessage) -> register(sender);
            case String m when m.equals(unregisterMessage) -> unregister(sender);
            default -> log.info("Invalid registration message from MSISDN: {}", sender);
        }
    }

    protected void register(String msisdn) {
        var subscription = repository.findByMsisdn(msisdn);

        subscription.ifPresentOrElse(subscriptionEntity ->  {
            var serviceStatus = subscriptionEntity.getHasActiveService();
            if (!serviceStatus) activateService(subscriptionEntity);
            else  log.info("Service is already active fro MSISDN: {}", msisdn);
        }, ()-> activateService(new SubscriptionEntity(msisdn, true)));
    }

    protected void unregister(String msisdn) {
        var subscription = repository.findByMsisdn(msisdn);

        subscription.ifPresentOrElse(subscriptionEntity -> {
            var serviceStatus = subscriptionEntity.getHasActiveService();
            if (serviceStatus) deactivateService(subscriptionEntity);
            else log.info("Service is already deactivated fro MSISDN: {}", msisdn);
        }, () -> log.info("MSISDN {} has never been activated for service", msisdn));
    }

    protected void activateService(SubscriptionEntity subscriptionEntity){
        subscriptionEntity.setHasActiveService(true);
        subscriptionEntity.setLastUpdated(LocalDateTime.now());
        repository.save(subscriptionEntity);
        log.info("MSISDN activated: {}", subscriptionEntity.getMsisdn());
    }

    protected void deactivateService(SubscriptionEntity subscriptionEntity){
        subscriptionEntity.setHasActiveService(false);
        subscriptionEntity.setLastUpdated(LocalDateTime.now());
        repository.save(subscriptionEntity);
        log.info("MSISDN deactivated: {}", subscriptionEntity.getMsisdn());
    }

}
