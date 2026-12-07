package ma.enset.beneficiaryservice.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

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
