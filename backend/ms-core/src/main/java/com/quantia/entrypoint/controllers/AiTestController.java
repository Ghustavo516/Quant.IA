package com.quantia.entrypoint.controllers;

import com.quantia.infrastructure.ai.SpringAiConversationAdapter;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiTestController {

    private final SpringAiConversationAdapter ai;

    public AiTestController(SpringAiConversationAdapter ai) {
        this.ai = ai;
    }

    @PostMapping("/chat")
    public String chat(@RequestBody String message){
        return ai.conversation(1L, 1L, "Teste");
    }
}
