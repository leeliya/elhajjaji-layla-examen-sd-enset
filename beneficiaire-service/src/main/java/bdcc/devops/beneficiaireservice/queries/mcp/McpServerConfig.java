package bdcc.devops.beneficiaireservice.queries.mcp;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpServerConfig {

    // Publie les methodes @Tool sur le serveur MCP (endpoint SSE : /sse)
    @Bean
    public ToolCallbackProvider beneficiaireTools(BeneficiaireMcpTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
}
