package pl.psokol.antiphishinggateway.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "subscriptions")
@NoArgsConstructor
public class SubscriptionEntity {
    @Id
    @GeneratedValue
    private Integer id;
    @Getter
    @NotBlank
    private String msisdn;
    @Getter
    @Setter
    @Column(nullable = false)
    private Boolean hasActiveService;

    @Setter
    private LocalDateTime lastUpdated;

    public SubscriptionEntity(String msisdn, Boolean hasActiveService) {
        this.msisdn = msisdn;
        this.hasActiveService = hasActiveService;
        this.lastUpdated = LocalDateTime.now();
    }


}
