package com.yupi.yuaiagent.advisor;

import com.yupi.yuaiagent.exception.BusinessException;
import com.yupi.yuaiagent.exception.ErrorCode;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;

import java.util.List;

public class BannedWordAdvisor implements BaseAdvisor {

    private final List<String> bannedWords;

    public BannedWordAdvisor(List<String> bannedWords){
        this.bannedWords= bannedWords;
    }
    @Override
    public ChatClientRequest before(ChatClientRequest request, AdvisorChain chain) {
        String text = request.prompt().getUserMessage().getText();
        if(bannedWords.stream().anyMatch(text::contains)){
            throw new BusinessException(ErrorCode.INVALID_ARGUMENT);
        }
        return request;
    }

    @Override
    public ChatClientResponse after(ChatClientResponse chatClientResponse, AdvisorChain advisorChain) {
        return chatClientResponse;
    }

    @Override
    public int getOrder() {
        return -200;
    }
}
/**
 * 1.用 Spring Boot 的 @ConfigurationProperties 把 YAML 里的词表读成 List<String>，再传给 BannedWordAdvisor。
 * 2.在 com.yupi.yuaiagent.config 包下新建 ModerationProperties.java。Spring Boot 会把 YAML 的 banned-words 绑定到 Java 的 bannedWords。
 *
 * 3.Spring Boot 从 YAML 读到 ["  测试禁词  ", "   "]，传给构造器后，调用 moderationProperties.bannedWords() 得到的就是 ["测试禁词"]。
 * @ConfigurationProperties 负责从配置绑定数据，`record` 负责承载数据。
 *
 * [LoveApp.java (line 34)]现在通过构造器接收 ModerationProperties，再把 bannedWords() 传给 [BannedWordAdvisor (line 20)]。
 */