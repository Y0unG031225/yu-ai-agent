package com.yupi.yuaiagent.app;

import com.yupi.yuaiagent.advisor.BannedWordAdvisor;
import com.yupi.yuaiagent.config.ModerationProperties;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;

@SpringBootTest
class GreetingPromptExampleTest {

    @Autowired
    private ChatModel chatModel;

    @Autowired
    private ModerationProperties moderationProperties;

    // 用来接收 AI 提取出的两个值
    public record GreetingProfile(String username, String language) {
    }

    @Test
    void renderPromptFromGreeting() throws IOException {
        String greeting = "你好，我叫小杨";

        // 第一步：调用 AI，从这句问候里提取姓名和语言
        GreetingProfile profile = extractProfile(greeting);

        // 第二步：用 Java 把提取结果填进模板
        String renderedPrompt = renderReportPrompt(profile);

        System.out.println("识别结果：" + profile);
        System.out.println("渲染后的提示词：");
        System.out.println(renderedPrompt);
    }

    private GreetingProfile extractProfile(String greeting) {
        ChatClient client = ChatClient.builder(chatModel)
                .defaultAdvisors(new BannedWordAdvisor(moderationProperties.bannedWords()))
                .build();

        GreetingProfile profile = client.prompt()
                .system("""
                        从用户的问候中提取两个字段。
                        username 是用户明确说出的自己的名字，未自报姓名时返回空字符串。
                        language 是用户这句话主要使用的语言，例如中文或英语。
                        无法判断语言时返回空字符串。
                        """)
                .user(greeting)
                .call()
                .entity(GreetingProfile.class);

        return Objects.requireNonNull(profile, "模型没有返回姓名和语言");
    }

    private String renderReportPrompt(GreetingProfile profile) throws IOException {
        String username = profile.username();
        if (username == null || username.isBlank()) {
            username = "用户";
        }

        String language = profile.language();
        if (language == null || language.isBlank()) {
            language = "中文";
        }

        var resource = new ClassPathResource("templates/love-report.st");
        String templateText = resource.getContentAsString(StandardCharsets.UTF_8);
        var template = new SystemPromptTemplate(templateText);

        return template.render(Map.of(
                "username", username,
                "language", language
        ));
    }
}