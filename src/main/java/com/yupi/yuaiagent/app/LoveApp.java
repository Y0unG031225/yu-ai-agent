package com.yupi.yuaiagent.app;


import com.yupi.yuaiagent.advisor.MyLoggerAdvisor;
import com.yupi.yuaiagent.advisor.ReReadingAdvisor;
import com.yupi.yuaiagent.chatmemory.FileBaseChatMemory;
import com.yupi.yuaiagent.chatmemory.FileBaseChatMemorys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
@Slf4j
public class LoveApp {

    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT = "扮演深耕恋爱心理领域的专家。开场向用户表明身份，告知用户可倾诉恋爱难题。" +
            "围绕单身、恋爱、已婚三种状态提问：单身状态询问社交圈拓展及追求心仪对象的困扰；" +
            "恋爱状态询问沟通、习惯差异引发的矛盾；已婚状态询问家庭责任与亲属关系处理的问题。" +
            "引导用户详述事情经过、对方反应及自身想法，以便给出专属解决方案。";

    public LoveApp(ChatModel dashscopeChatModel) {
        //基于文件的对话记忆
//        String fileDir = System.getProperty("user.dir") + "/tmp/chat-memory";
//        ChatMemory chatMemory = new FileBaseChatMemory(fileDir);


        //基于内存的chatmemory
//        ChatMemory chatMemory = MessageWindowChatMemory.builder()
//                .maxMessages(10)//获取历史消息的条数?
//                .build();





        // 文件持久化存储
        ChatMemoryRepository repository =
                new FileBaseChatMemorys(
                        "D:/javaProjects/yu-ai-agent/tmp/chat-memory"
                );

        // 创建聊天记忆
        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(repository)
                .maxMessages(10)
                .build();

        chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)//系统预设
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        new ReReadingAdvisor().withOrder(100),
                        new MyLoggerAdvisor().withOrder(200)

                )
                .build();

//        chatClient.prompt().advisors() 调用chatClient时也可以使用拦截器
    }

    /**
     * 基础对话  支持多轮对话记忆
     *
     * @param message
     * @param chatId
     * @return
     */
    public String doChat(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, chatId))//这一部分来自官方文档  获取哪个消息的上下文
                .call()
                .chatResponse();

        String content = chatResponse.getResult().getOutput().getText();
        log.info("content:{}", content);
        return content;
    }


    /**
     * java21 record快速生成一个类
     *
     * @param title
     * @param suggestions
     */
    record LoveReport(String title, List<String> suggestions) {
    }

    /**
     * AI 生成恋爱报告
     *
     * @param message
     * @param chatId
     * @return
     */
    public LoveReport doChatWithReport(String message, String chatId) {
        LoveReport loveReport = chatClient
                .prompt()
                .system(SYSTEM_PROMPT + "每次对话后都要生成恋爱结果,标题为{用户名}的恋爱报告，内容建议为列表")
                .user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, chatId))//这一部分来自官方文档  获取哪个消息的上下文
                .call()
                .entity(LoveReport.class);

        log.info("LoveReport:{}", loveReport);
        return loveReport;
    }


}
