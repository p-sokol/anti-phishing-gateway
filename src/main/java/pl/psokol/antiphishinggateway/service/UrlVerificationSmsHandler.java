package pl.psokol.antiphishinggateway.service;

import feign.FeignException;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import pl.psokol.antiphishinggateway.domain.entity.LinkEntity;
import pl.psokol.antiphishinggateway.domain.model.*;
import pl.psokol.antiphishinggateway.domain.repository.LinkRepository;
import pl.psokol.antiphishinggateway.domain.repository.SubscriptionRepository;
import pl.psokol.antiphishinggateway.integration.evaluateuri.EvaluateUriClient;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Slf4j
@Component
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class UrlVerificationSmsHandler implements SmsHandler {
    private static final Pattern URL_PATTERN =
            Pattern.compile("(?i)\\b((?:https?://|www\\d{0,3}[.]|[a-z0-9.\\-]+[.][a-z]{2,4}/)(?:[^\\s()<>]+|\\(([^\\s()<>]+|(\\([^\\s()<>]+\\)))*\\))+(?:\\(([^\\s()<>]+|(\\([^\\s()<>]+\\)))*\\)|[^\\s`!()\\[\\]{};:'\".,<>?«»“”‘’]))");
    private final SubscriptionRepository subscriptionRepository;
    private final LinkRepository linkRepository;
    private final EvaluateUriClient evaluateUriClient;

    @Getter
    private SmsHandler next;

    @Value("${url-verification.confidence-threshold}")
    private String confidenceThresholdText;

    private ConfidenceLevel confidenceThreshold;

    @PostConstruct
    private void init() {
        try {
            confidenceThreshold = ConfidenceLevel.valueOf(confidenceThresholdText);
            log.info("Confidence Threshold set to: {}", confidenceThresholdText);
        }catch (IllegalArgumentException e) {
            log.warn("Setting confidence threshold from the configuration failed. Default level - HIGHER will be used.");
            confidenceThreshold = ConfidenceLevel.HIGHER;
        }
    }

    @Override
    public void setNext(SmsHandler smsHandler) { next = smsHandler; }

    @Override
    @Transactional
    public void handle(SmsMessage smsMessage) {
        var urls = findURLs(smsMessage.message());
        var isSubscribed = verifySubscriptionStatus(smsMessage.recipient());

        boolean blocked =
                switch((Boolean) urls.isEmpty()) {
                    case Boolean b when !b && isSubscribed -> {
                        log.info("Qualifies for malicious URL verification: {}", smsMessage.message());
                        yield verifyUrls(urls);
                    }
                    default -> false;
                };

        if (blocked) {
            log.info("blocking a message with malicious URL: {}", smsMessage.message());
        } else if (next != null) {
            next.handle(smsMessage);
        }
    }

    protected boolean verifySubscriptionStatus(String msisdn) {
        return subscriptionRepository.findByMsisdn(msisdn)
                .map(sub ->
                        switch (sub.getHasActiveService()) {
                            case Boolean b -> b; // Automatycznie obsłuży true/false
                            case null -> false;
                        })
                .orElse(false); // Jeśli nie znaleziono subskrypcji w bazie
    }

    protected List<String> findURLs(String message) {
        return URL_PATTERN.matcher(message)
                .results()                          // Tworzy Stream<MatchResult>
                .map(m -> m.group())    // Wyciąga tekst dopasowania
                .toList();                          // Zbiera do listy (Java 16+)
    }

    protected boolean checkConfidenceThreshold(Map<ThreatType, ConfidenceLevel> scores) {

        return scores.values().stream()
                .anyMatch(confidenceLevel -> confidenceLevel.compareTo(confidenceThreshold) >= 0);
    }

    protected boolean verifyURLByAPI(String url) {
        try{
            var request = new VerificationRequest(url, List.of(ThreatType.SOCIAL_ENGINEERING, ThreatType.MALWARE, ThreatType.UNWANTED_SOFTWARE), true);
            var response = evaluateUriClient.verifyURL(request);

            persistVerifiedLink(url, response);
            log.info("Verified link with url: {} and persisted the response in DB", url);
            return checkConfidenceThreshold(response.toThreatTypeConfidenceLevelMap());
        } catch (FeignException e) {
            log.warn("Failed to verify URL during API call: {}", e.getMessage());
            return false;
        }
    }

    protected void persistVerifiedLink(String url, VerificationResponse response) {
        var linkEntity = new LinkEntity(url, response.toThreatTypeConfidenceLevelMap());
        linkRepository.save(linkEntity);
    }

    protected boolean verifyUrlUsingHistoricalData(LinkEntity linkEntity) {
        log.info("Verifying link {} in DB", linkEntity.getUrl());
        return checkConfidenceThreshold(linkEntity.getScores());
    }

    protected boolean verifyUrls(List<String> urls){
        return urls.stream().anyMatch(url -> verifyUrl(url));
    }

    protected boolean verifyUrl(String url) {
        var savedLink = linkRepository.findByUrl(url);

        return savedLink
                .map( link -> verifyUrlUsingHistoricalData(link))
                .orElseGet( ()-> verifyURLByAPI(url));
    }
}
