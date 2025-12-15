package pl.psokol.antiphishinggateway.domain.repository;

import org.springframework.data.repository.CrudRepository;
import pl.psokol.antiphishinggateway.domain.entity.LinkEntity;

import java.util.Optional;

public interface LinkRepository extends CrudRepository<LinkEntity, Integer> {
    Optional<LinkEntity> findByUrl(String url);
}
