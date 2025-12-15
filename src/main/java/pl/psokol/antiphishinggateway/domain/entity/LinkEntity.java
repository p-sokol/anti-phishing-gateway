package pl.psokol.antiphishinggateway.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import pl.psokol.antiphishinggateway.domain.model.ConfidenceLevel;
import pl.psokol.antiphishinggateway.domain.model.ThreatType;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "links")
@AllArgsConstructor
@NoArgsConstructor
public class LinkEntity{
    @Id
    @GeneratedValue
    private Integer id;
    @Getter
    @NotBlank
    private String url;

    @Getter(AccessLevel.NONE)
    @ElementCollection
    @CollectionTable(name = "link_threats")
    private Map<ThreatType, ConfidenceLevel> scores = new HashMap<>();

    public Map<ThreatType, ConfidenceLevel> getScores() {
        return Collections.unmodifiableMap(scores);
    }

    public void addScores(Map<ThreatType, ConfidenceLevel> threatMap) {
        scores.putAll(threatMap);
    }

    public LinkEntity(String url, Map<ThreatType, ConfidenceLevel> threatMap) {
        this.url = url;
        addScores(threatMap);
    }

}
