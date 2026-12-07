package ma.enset.chatbotservice.agents;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ma.enset.chatbotservice.tools.LoggingToolCallback;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class BankAgent {
    private static final Logger log = LoggerFactory.getLogger(BankAgent.class);
    private static final String SYSTEM_PROMPT = """
            Tu es un assistant bancaire. Tu reponds uniquement a partir des donnees obtenues via les outils
            mis a ta disposition (beneficiaires et virements). Tu n'inventes jamais de donnees.
            Si l'information n'est pas disponible via les outils, dis-le clairement.
            Pour trouver les virements d'un beneficiaire dont on connait le nom, cherche d'abord son identifiant
            avec l'outil de recherche par nom, puis utilise l'outil des virements par beneficiaire.
            Les montants sont en dirhams (DH). Statuts : PENDING = en attente, EXECUTED = execute,
            REJECTED = rejete, CANCELED = annule.
            Reponds toujours en francais, de facon claire et concise.
            """;

    private final ChatClient chatClient;

    public BankAgent(ChatClient.Builder builder, ToolCallbackProvider toolCallbackProvider, ChatMemory chatMemory) {
        ToolCallback[] tools = Arrays.stream(toolCallbackProvider.getToolCallbacks())
                .map(LoggingToolCallback::new)
                .toArray(ToolCallback[]::new);
        log.info("Outils MCP disponibles : {}", Arrays.stream(tools)
                .map(t -> t.getToolDefinition().name()).toList());

        this.chatClient = builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultToolCallbacks(tools)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        new SimpleLoggerAdvisor())
                .build();
    }

    public String askAgent(String query, String conversationId) {
        return chatClient.prompt()
                .user(query)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }
}
