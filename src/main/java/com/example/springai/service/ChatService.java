package com.example.springai.service;

import com.example.springai.entity.Student;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    //Ollama LLM : OllamaChatModel
    private  final OllamaChatModel chatModel;
    private final ChatClient chatClient;
  /*  public ChatService(OllamaChatModel ollamaChatModel) {
        this.chatClient=ChatClient.builder(ollamaChatModel).build();
    }*/
    public ChatService(OllamaChatModel chatModel, ChatClient.Builder builder){
        this.chatModel = chatModel;
        this.chatClient=builder.build();
    }
    // 더미데이터 5명(TEXT, EXCEL, PDF, DB) RAG(1536차원=Vector Database), MCP
    private static final String STUDENTS="""
      이름: 나길동 | 학교: 마이스터고 | 전화번호: 010-1111-1111 | 이메일: aaa@aaa.kr
      이름: 김길동 | 학교: 서석고 | 전화번호: 010-2222-1111 | 이메일: bbb@bbb.kr
      이름: 이길동 | 학교: 대동고 | 전화번호: 010-3333-1111 | 이메일: ccc@ccc.kr
    """;

    public List<Student> chatService(){
      String systemRule= """
              당신은 HR 도우미 입니다.
              아래 학생 목록(3명)정보만 근거로 JSON 예시 구조로 답하세요.
              목록에 없는 이름이나 정보는 "목록에 없습니다" 라고 답하세요.
              응답은 한국어로 하세요.
              요청이 특정 필드(학교/전화번호/이메일)라면 그 필드만 간결하게 답하세요.  
              JSON 예시:
              { name, school, phone, email }    
                           
              """;
      String userContent= """
              [학생 목록 시작]
               %s
              [학생 목록 끝]
              질문: 학생 전체 목록을 보여줘
              """.formatted(STUDENTS);

      return chatClient.prompt()
                .system(systemRule) // 규칙, 역할...
                .user(userContent)
                .call()
                .entity(new ParameterizedTypeReference<List<Student>>() {}); //Bean Output Converter 작동
             //   .content(); // ChatResponse -> content()
    }

    public Student chatServicePojo(String question){

        BeanOutputConverter<Student> beanOutputConverter =
                new BeanOutputConverter<>(Student.class);
        String format = beanOutputConverter.getFormat();

        String systemRule= """
              당신은 HR 도우미 입니다.
              아래 학생 목록(3명)정보만 근거로 JSON 예시 구조로 답하세요.
              목록에 없는 이름이나 정보는 "목록에 없습니다" 라고 답하세요.
              응답은 한국어로 하세요.
              요청이 특정 필드(학교/전화번호/이메일)라면 그 필드만 간결하게 답하세요.  
              JSON 예시:
              %s               
              """.formatted(format);

        SystemMessage systemMessage=new SystemMessage(systemRule);

        String userContent= """
              [학생 목록 시작]
               %s
              [학생 목록 끝]
              질문: %s
              """.formatted(STUDENTS, question);

        UserMessage userMessage=new UserMessage(userContent);

        System.out.println(format); // ?
        Prompt prompt = new Prompt(List.of(userMessage, systemMessage));

        Generation generation = chatModel.call(prompt).getResult();
        Student student = beanOutputConverter.convert(generation.getOutput().getText());
        return student;
    }
}
