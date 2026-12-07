package ma.enset.beneficiaryservice.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Prouve que la configuration vient de config-service (config-repo/beneficiary-service.properties).
 * Apres modification du config-repo : POST /actuator/refresh pour recharger la valeur.
 */
@RestController
@RefreshScope
public class ConfigMessageController {

    @Value("${app.message:Config locale (config-service non joignable)}")
    private String message;

    @GetMapping("/config/message")
    public String message() {
        return message;
    }
}
