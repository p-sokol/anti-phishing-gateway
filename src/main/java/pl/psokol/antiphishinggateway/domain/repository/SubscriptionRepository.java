package pl.psokol.antiphishinggateway.domain.repository;

import org.springframework.data.repository.CrudRepository;
import pl.psokol.antiphishinggateway.domain.entity.SubscriptionEntity;

import java.util.Optional;

public interface SubscriptionRepository extends CrudRepository<SubscriptionEntity, Integer> {
    Optional<SubscriptionEntity> findByMsisdn(String msisdn);
}
