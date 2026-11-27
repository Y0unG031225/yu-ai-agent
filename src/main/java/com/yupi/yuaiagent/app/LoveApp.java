package com.yupi.yuaiagent.app;


import com.yupi.yuaiagent.advisor.BannedWordAdvisor;
import com.yupi.yuaiagent.advisor.MyLoggerAdvisor;
import com.yupi.yuaiagent.advisor.ReReadingAdvisor;
import com.yupi.yuaiagent.config.ModerationProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.util.MimeType;
import java.nio.charset.StandardCharsets;
import java.util.List;




@Component
@Slf4j
public class LoveApp {

    @jakarta.annotation.Resource
    private VectorStore loveAppVectorStore;

    @jakarta.annotation.Resource
    private Advisor loveAppRagCloudAdvisor;

    private final ChatClient chatClient;

    private final ChatClient nameExtractor;

    private static final String SYSTEM_PROMPT = "扮演深耕恋爱心理领域的专家。开场向用户表明身份，告知用户可倾诉恋爱难题。" +
            "围绕单身、恋爱、已婚三种状态提问：单身状态询问社交圈拓展及追求心仪对象的困扰；" +
            "恋爱状态询问沟通、习惯差异引发的矛盾；已婚状态询问家庭责任与亲属关系处理的问题。" +
            "引导用户详述事情经过、对方反应及自身想法，以便给出专属解决方案。";


    private static final Resource REPROT_TEMPLATE = new ClassPathResource("templates/love-report.st");





    /**
     *
     * @param dashscopeChatModel 调用阿里百炼模型的对象
     * pom.xml 加了 DashScope Starter。它读取 spring.ai.dashscope 下的配置
     * 自动创建 DashScopeChatModel。这个类实现了 ChatModel，所以构造器可以用接口类型接收它。
     * @param moderationProperties 违禁词对象
     * 在启动类写了 @EnableConfigurationProperties(ModerationProperties.class)。
     * Spring Boot 读取 YAML 里的 app.moderation.banned-words，把词表绑定到这个 record。
     *
     * @param repository 负责把聊天消息读写到 MySQL 的仓库对象
     */
    public LoveApp(ChatModel dashscopeChatModel, ModerationProperties moderationProperties ,JdbcChatMemoryRepository repository) {
        //基于文件的对话记忆
//        String fileDir = System.getProperty("user.dir") + "/tmp/chat-memory";
//        ChatMemory chatMemory = new FileBaseChatMemory(fileDir);


        //基于内存的chatmemory
//        ChatMemory chatMemory = MessageWindowChatMemory.builder()
//                .maxMessages(10)//获取历史消息的条数?
//                .build();


        // 文件持久化存储
//        ChatMemoryRepository repository =
//                new FileBaseChatMemorys(
//                        "D:/javaProjects/yu-ai-agent/tmp/chat-memory"
//                );



        // 创建聊天记忆
        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(repository)
                .maxMessages(10)
                .build();

        chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)//系统预设
                .defaultAdvisors(
                        new BannedWordAdvisor(moderationProperties.bannedWords()),
                        MessageChatMemoryAdvisor.builder(chatMemory).order(0).build(),
                        new ReReadingAdvisor().withOrder(100)

                )
                .build();


        //在构造器中初始化nameExtractor   自己测试的从用户说的话中提取自己的名字的ChatClient
        nameExtractor = ChatClient.builder(dashscopeChatModel)
                .defaultAdvisors(
                        new BannedWordAdvisor(moderationProperties.bannedWords())
                )
                .build();

//        chatClient.prompt().advisors() 调用chatClient时也可以使用拦截器
    }


    public String doChat(String message, String chatId) {
        return doChat(message, chatId, null, null);
    }
    /**
     * 基础对话  支持多轮对话记忆
     * 11.17改为多模态版本
     * @param message
     * @param chatId
     * @return
     */
    public String doChat(String message, String chatId, Resource image, MimeType mimeType) {
//        ChatResponse chatResponse = chatClient
        String content = chatClient
                .prompt()
                .user(user->
                        {
                            user.text(message);
                            if (image != null) {
                                user.media(mimeType, image);
                            }
                        })
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, chatId))//这一部分来自官方文档  获取哪个消息的上下文
                .call()
//                .chatResponse();
                .content();

//        String content = chatResponse.getResult().getOutput().getText();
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
    public LoveReport doChatWithReport(String message, String chatId, String username, String language) {
//        LoveReport loveReport = chatClient
//                .prompt()
//                .system(SYSTEM_PROMPT + "每次对话后都要生成恋爱结果,标题为{用户名}的恋爱报告，内容建议为列表")
//                .user(message)
//                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, chatId))//这一部分来自官方文档  获取哪个消息的上下文
//                .call()
//                .entity(LoveReport.class);

        //改进版从文件资源中读提示词
        LoveReport loveReport = chatClient.prompt()
                .system(system -> system
                        .text(REPROT_TEMPLATE, StandardCharsets.UTF_8)
                        .param("username", username)
                        .param("language", language))
                .user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .entity(LoveReport.class);


        log.info("LoveReport:{}", loveReport);
        return loveReport;
    }


    //从问候中提取提示词参数  带入后再输出结果  （结构化输出）
    record ExtractedName(String username ,String language){}

    public String replyToGreeting(String message,String chatId){
        ExtractedName extracted = nameExtractor.prompt()
                .system("""
                        提取用户在本轮消息中明确说出的自己的名字。
                        用户没有介绍自己的名字时，username 返回空字符串。
                        用户如果说的什么语言，language就返回什么，默认为中文。
                        """)
                .user(message)
                .call()
                .entity(ExtractedName.class);


        String extractedUsername = extracted == null ? "" : extracted.username();
        String language= extracted.language();
        String username = (extractedUsername == null || extractedUsername.isBlank())
                ? "朋友"
                : extractedUsername;


        return chatClient.prompt().system(s->s.text(REPROT_TEMPLATE,StandardCharsets.UTF_8)
                .param("username",username)
                .param("language",language))
                .user(message)
                .advisors(a->a.param(ChatMemory.CONVERSATION_ID,chatId))
                .call()
                .content();
    }




    public String doChatWithRag(String message, String chatId,Resource image, MimeType mimeType){

        ChatResponse chatResponse = chatClient
                .prompt()
                .system(system -> system
                        .text(REPROT_TEMPLATE, StandardCharsets.UTF_8)
                        .param("username","yang")
                        .param("language", "中文"))
                .user(user-> {
                    user.text(message);
                    if (image != null) {
                        user.media(mimeType, image);
                    }
                })
                .advisors(spec->spec.param(ChatMemory.CONVERSATION_ID, chatId)
//                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY,10)    我已经设置了滑动窗口 这句就没有必要在设置了
                )
                .advisors(new MyLoggerAdvisor())
                .advisors(QuestionAnswerAdvisor.builder(loveAppVectorStore).build())//新版SpringAI改成了build模式
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content {}",content);
    return content;

    }



    public String doChatWithRagCloud(String message, String chatId) {
        String content = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .advisors(new MyLoggerAdvisor())
                .advisors(loveAppRagCloudAdvisor)
                .call()
                .content();
        log.info("content: {}", content);
        return content;
    }





}
