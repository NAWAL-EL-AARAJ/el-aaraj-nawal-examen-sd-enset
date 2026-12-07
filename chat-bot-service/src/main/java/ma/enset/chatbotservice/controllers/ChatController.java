package ma.enset.chatbotservice.controllers;

import ma.enset.chatbotservice.agents.BankAgent;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {
    private final BankAgent bankAgent;

    public ChatController(BankAgent bankAgent) {
        this.bankAgent = bankAgent;
    }

    @GetMapping(value = "/chat", produces = MediaType.TEXT_PLAIN_VALUE)
    public String chat(@RequestParam String query,
                       @RequestParam(defaultValue = "default") String conversationId) {
        return bankAgent.askAgent(query, conversationId);
    }
}
