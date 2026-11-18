package com.yupi.yuaiagent.app;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.util.MimeType;


@Component
@Slf4j
public class VisionApp {

    private final ChatClient chatClient;

    //从文件中读取提示词
    private static final org.springframework.core.io.Resource VERSION_TEMPLATE = new ClassPathResource("templates/visiontest.st");

    public VisionApp(ChatModel dashscopeChatModel){
        chatClient = ChatClient.builder(dashscopeChatModel).build();
    }

    public String explainImage(String question, Resource image,MimeType mimeType){
        String content = chatClient.prompt()
                .system(VERSION_TEMPLATE)
                .user(user -> user.text(question).media(mimeType, image))
                .call()
                .content();


        return content;
    }

}
