package ma.enset.beneficiaryservice.config;

import ma.enset.beneficiaryservice.query.mcp.BeneficiaryMcpTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpServerConfig {

    /**
     * Enregistre les outils @Tool aupres du serveur MCP (transport SSE : /sse).
     */
    @Bean
    public ToolCallbackProvider beneficiaryTools(BeneficiaryMcpTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
}
