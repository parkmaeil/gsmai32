package com.example.springai.controller;

import com.example.springai.entity.Student;
import com.example.springai.service.ChatService;
import com.example.springai.service.EmbeddingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/*@RestController
@RequestMapping("/api")*/
public class ChatController {

    public final ChatService chatService;
    private final EmbeddingService embeddingService;
    public ChatController(ChatService chatService, EmbeddingService embeddingService) {
        this.chatService = chatService;
        this.embeddingService = embeddingService;
    }

    @GetMapping("/chat")
    public List<Student> chat(){ // content=sdsdsds
       return chatService.chatService();
    }

    @GetMapping("/embedd")
    public String embedd(){
        return embeddingService.processEmbedding();
    }
    record Input(String name, String school){ }
    record Question(String content){ }

}
