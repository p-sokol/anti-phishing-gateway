package pl.psokol.antiphishinggateway.integration.evaluateuri;

import jakarta.validation.constraints.Email;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import pl.psokol.antiphishinggateway.domain.model.VerificationRequest;
import pl.psokol.antiphishinggateway.domain.model.VerificationResponse;

@FeignClient(name = "evaluate-uri", url = "${url-verification.api-url}")
public interface EvaluateUriClient {
    @RequestMapping(method = RequestMethod.POST, value = "/v1eap1:evaluateUri")
    VerificationResponse verifyURL(@RequestBody VerificationRequest verificationRequest);
}
