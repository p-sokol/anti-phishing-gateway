package pl.psokol.antiphishinggateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "pl.psokol.antiphishinggateway.integration")
public class AntiPhishingGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(AntiPhishingGatewayApplication.class, args);
    }

}
