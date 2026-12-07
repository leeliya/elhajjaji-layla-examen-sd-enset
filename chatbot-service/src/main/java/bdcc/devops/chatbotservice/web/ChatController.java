package bdcc.devops.chatbotservice.web;

import bdcc.devops.chatbotservice.agents.BanqueAgent;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@AllArgsConstructor
public class ChatController {

    private final BanqueAgent agent;

    @GetMapping(value = "/ask", produces = "text/plain;charset=UTF-8")
    public String ask(@RequestParam String question) {
        return agent.ask(question);
    }
}
