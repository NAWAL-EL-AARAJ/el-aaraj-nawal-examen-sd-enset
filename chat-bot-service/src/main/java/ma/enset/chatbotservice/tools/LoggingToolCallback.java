package ma.enset.chatbotservice.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.tool.metadata.ToolMetadata;

/**
 * Decorateur d'un ToolCallback MCP : trace dans les logs chaque outil appele par le LLM,
 * avec ses arguments et sa reponse.
 */
public class LoggingToolCallback implements ToolCallback {
    private static final Logger log = LoggerFactory.getLogger(LoggingToolCallback.class);
    private final ToolCallback delegate;

    public LoggingToolCallback(ToolCallback delegate) {
        this.delegate = delegate;
    }

    @Override
    public ToolDefinition getToolDefinition() {
        return delegate.getToolDefinition();
    }

    @Override
    public ToolMetadata getToolMetadata() {
        return delegate.getToolMetadata();
    }

    @Override
    public String call(String toolInput) {
        return call(toolInput, null);
    }

    @Override
    public String call(String toolInput, ToolContext toolContext) {
        String name = delegate.getToolDefinition().name();
        log.info(">>> Outil MCP appele : {} | arguments : {}", name, toolInput);
        String result = toolContext == null ? delegate.call(toolInput) : delegate.call(toolInput, toolContext);
        log.info("<<< Reponse de {} : {}", name, result);
        return result;
    }
}
