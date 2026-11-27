package com.yupi.yuaiagent.app;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.UUID;


@SpringBootTest
public class RecommendAppTest {


    @Resource
    private RecommendApp recommendApp; // 请替换为包含 doChat 方法的实际类名

    @Test
    @DisplayName("测试单轮 RAG 知识库精准检索推荐")
    void testDoChatWithRag() {
        String chatId = UUID.randomUUID().toString();
        String message = "帮我推荐上海25到30岁、喜欢艺术或设计的女生";
        String answer = recommendApp.doChat(message, chatId);
        System.out.println("===== 单轮 RAG 检索结果 =====");
        System.out.println(answer);
        Assertions.assertNotNull(answer, "返回内容不应为 null");
        Assertions.assertFalse(answer.isBlank(), "返回内容不应为空白");
    }
    @Test
    @DisplayName("测试同一 chatId 下的多轮对话上下文记忆")
    void testDoChatMultiTurnMemory() {
        String chatId = UUID.randomUUID().toString();
        // 第一轮：按条件检索
        String firstMsg = "有没有性格温柔、喜欢小动物的女生？";
        String firstAnswer = recommendApp.doChat(firstMsg, chatId);
        System.out.println("===== 第一轮回复 =====");
        System.out.println(firstAnswer);
        Assertions.assertNotNull(firstAnswer);
        Assertions.assertFalse(firstAnswer.isBlank());
        // 第二轮：基于上一轮推荐结果追问（验证 ChatMemory 是否生效）
        String secondMsg = "刚才推荐的里面，哪一位在杭州？请再帮我写一句和她聊天的开场白";
        String secondAnswer = recommendApp.doChat(secondMsg, chatId);
        System.out.println("===== 第二轮回复 =====");
        System.out.println(secondAnswer);
        Assertions.assertNotNull(secondAnswer);
        Assertions.assertFalse(secondAnswer.isBlank());
    }
    @Test
    @DisplayName("测试知识库无完全匹配条件时的兜底与防幻觉表现")
    void testDoChatNoExactMatch() {
        String chatId = UUID.randomUUID().toString();
        String message = "帮我找一位在哈尔滨、50岁、职业是宇航员的对象";
        String answer = recommendApp.doChat(message, chatId);
        System.out.println("===== 无完全匹配时的回复 =====");
        System.out.println(answer);
        Assertions.assertNotNull(answer);
        Assertions.assertFalse(answer.isBlank());
    }
}
