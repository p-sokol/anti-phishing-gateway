package pl.psokol.antiphishinggateway.service;

import org.junit.jupiter.api.BeforeEach;
import pl.psokol.antiphishinggateway.domain.model.ConfidenceLevel;
import pl.psokol.antiphishinggateway.domain.model.ThreatType;
import pl.psokol.antiphishinggateway.domain.repository.LinkRepository;
import pl.psokol.antiphishinggateway.domain.repository.SubscriptionRepository;
import pl.psokol.antiphishinggateway.integration.evaluateuri.EvaluateUriClient;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

    @ExtendWith(MockitoExtension.class)
    class UrlVerificationSmsHandlerTest {

        @Mock
        private SubscriptionRepository subscriptionRepository;

        @Mock
        private LinkRepository linkRepository;

        @Mock
        private EvaluateUriClient evaluateUriClient;

        private UrlVerificationSmsHandler urlVerificationSmsHandler;
        @BeforeEach
        void setUp() {
            urlVerificationSmsHandler =
                    new UrlVerificationSmsHandler(
                            subscriptionRepository,
                            linkRepository,
                            evaluateUriClient
                    );
        }

        @Test
        void shouldFindAllUrlsInMultilineSms() {
            // given
            String sms = """
                coś tam coć
                sdsdsd http://localhost:8080/swagger-ui/index.html dssd
                df ghh https://www.m-bonk.pl.ng/personal-data fff
                ssdds www.wyborcza.pl   ooo
                """;

            // when
            List<String> urls = urlVerificationSmsHandler.findURLs(sms);

            // then
            assertThat(urls)
                    .hasSize(3)
                    .containsExactly(
                            "http://localhost:8080/swagger-ui/index.html",
                            "https://www.m-bonk.pl.ng/personal-data",
                            "www.wyborcza.pl"
                    );
        }

        @Test
        void shouldReturnEmptyListIfNoUrlsFound() {
            String sms = """
                To decyzja bardzo trudna, nie tylko ze względu za zasługi Rafała, 
                ale też wiele lat współpracowaliśmy na linii zawodnik - trener, 
                jak i w sztabie. Czasem przychodzi moment, ze formuła się wyczerpuje. 
                Nie wpływa na poziom wdzięczności, nie zmieni zasług Rafała dla tego klubu. 
                Klub uhonoruje go z Rakowem, na co w pełni zasługuje.
                """;

            // when
            List<String> urls = urlVerificationSmsHandler.findURLs("");

            //then
            assertThat(urls).isEmpty();
        }

}
