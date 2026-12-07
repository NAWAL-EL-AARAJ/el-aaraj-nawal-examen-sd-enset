package ma.enset.transferservice.config;

import ma.enset.transferservice.query.mcp.TransferMcpTools;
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
    public ToolCallbackProvider transferTools(TransferMcpTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
}
