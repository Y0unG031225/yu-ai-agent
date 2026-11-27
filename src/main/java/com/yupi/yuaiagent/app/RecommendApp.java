package com.yupi.yuaiagent.app;

import com.yupi.yuaiagent.advisor.BannedWordAdvisor;
import com.yupi.yuaiagent.advisor.ReReadingAdvisor;
import com.yupi.yuaiagent.config.ModerationProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;


@Component
@Slf4j
public class RecommendApp {


    private final ChatClient chatClient;

    private static final Resource REPROT_TEMPLATE = new ClassPathResource("templates/recommend.st");




    public RecommendApp(ChatModel dashscopeChatModel, ModerationProperties moderationProperties, JdbcChatMemoryRepository repository) {

        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(repository)
                .maxMessages(10)
                .build();

        chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultAdvisors(
                        new BannedWordAdvisor(moderationProperties.bannedWords()),
                        MessageChatMemoryAdvisor.builder(chatMemory).order(0).build(),
                        new ReReadingAdvisor().withOrder(100))
                .build();
    }


    @jakarta.annotation.Resource
    private Advisor recommendAppRagCloudAdvisor;

    public String doChat(String message,String chatId){
        String content  = chatClient
                .prompt()
                .system(REPROT_TEMPLATE)
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .advisors(recommendAppRagCloudAdvisor)
                .call()
                .content();

        log.info("content {}",content);
        return content;

    }



}
