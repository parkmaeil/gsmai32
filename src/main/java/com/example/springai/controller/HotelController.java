package com.example.springai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class HotelController {

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    public HotelController(VectorStore vectorStore, ChatClient.Builder chatClient) {
        this.vectorStore = vectorStore;
        this.chatClient = chatClient
                .defaultAdvisors(QuestionAnswerAdvisor.builder(vectorStore)
                        .searchRequest(SearchRequest.builder().similarityThreshold(0.4).topK(5).build())
                        .build())
                .build();
    }

  @PostMapping("/hotel") //{ "question" : "질문내용" }
    private String hotel(@RequestBody Map<String, String> question){
        String ask=question.get("question");
        List<Document> results=vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(ask)
                        .similarityThreshold(0.7)
                        .topK(3)
                        .build()
        );
        System.out.println(results);
        String template= """
          당신은 LuxeStay Hotel의 고객지원 직원입니다.
          한국어로 정중하고 간결하게 대답하세요.
          컨텍스트에 답이 없으면 "모르겠습니다." 라고 대답하세요.
          [컨텍스트]
          {context}
          
          [질문]
          {question}                
                """;

        return chatClient.prompt()
                .user(u->u.text(template)
                        .param("context", results)
                        .param("question", ask)
                )
                .call()
                .content();
    }

  /*  @PostMapping("/hotel")
    private String hotel(@RequestBody Map<String, String> question){
        String ask = question.get("question");
        // Advisor를 사용하므로, 복잡한 템플릿과 직접적인 파라미터 매핑은 필요하지 않습니다.
        // 대신, 프롬프트는 단순하게 "사용자" 역할과 "질문"만 담으면 됩니다.
        // Advisor가 컨텍스트를 자동으로 찾아서 주입합니다.
        String simplePrompt = """
              당신은 LuxeStay Hotel의 고객지원 직원입니다.
              아래 질문에 오직 제공된 정보만을 사용하여 답변하세요.
              추측하거나 지어내지 말고, 한국어로 정중하고 간결하게 대답하세요.
              만약 답변할 수 없다면 "죄송합니다. 해당 정보는 찾을 수 없습니다." 라고 대답하세요.
              
              질문: {input}
            """;

        return chatClient.prompt()
                .user(u -> u.text(simplePrompt)
                        .param("input", ask) // 질문을 {input}으로 전달
                )
                .call()
                .content();
    }*/
}
