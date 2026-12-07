package bdcc.devops.chatbotservice.agents;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

@Service
public class BanqueAgent {

    private final ChatClient chatClient;

    // ToolCallbackProvider = les tools recuperes aupres des serveurs MCP
    public BanqueAgent(ChatClient.Builder builder, ToolCallbackProvider mcpTools) {
        this.chatClient = builder
                .defaultSystem("""
                        Tu es l'assistant de la banque. Tu reponds en francais, de facon concise.
                        Pour toute question sur les beneficiaires ou les virements, utilise
                        obligatoirement les outils mis a ta disposition et n'invente jamais de donnees.
                        Les montants sont en dirhams (DH).
                        Tu peux seulement consulter les donnees : tu ne peux ni creer, ni modifier,
                        ni annuler un virement.
                        """)
                .defaultToolCallbacks(mcpTools)
                .build();
    }

    public String ask(String question) {
        return chatClient.prompt().user(question).call().content();
    }
}
