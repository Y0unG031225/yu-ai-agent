package com.yupi.yuaiagent.app;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.MimeTypeUtils;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
class LoveAppTest {


    @Resource
    private LoveApp loveApp;

    /**
     * 多模态版本测试
     */
    @Test
    void testChat() {
        String chatId = UUID.randomUUID().toString();
        //第一轮
        String message = "你好，我是yang!,图片中是我的另一半,请你描述一下她";
        String imageAnswer = loveApp.doChat(message, chatId,new ClassPathResource("images/liang.png"),
                MimeTypeUtils.IMAGE_PNG);
        assertNotNull(imageAnswer);
        assertFalse(imageAnswer.isBlank());
        //第二轮
        message = "我想让另一半(她的名字叫凉)更爱我";
        String answer = loveApp.doChat(message, chatId);
        Assertions.assertNotNull(answer);
        //第三轮
        message = "我的另一半叫什么来着，刚才跟你说过";
        answer = loveApp.doChat(message, chatId);
        Assertions.assertNotNull(answer);
    }

    @Test
    void doChatWithReport(){
        LoveApp.LoveReport report = loveApp.doChatWithReport(
                "最近我们因为周末安排经常争吵，我应该怎么沟通？",
                UUID.randomUUID().toString(),
                "Yang",
                "中文"
        );

        Assertions.assertNotNull(report);
        Assertions.assertNotNull(report.title());
        Assertions.assertFalse(report.suggestions().isEmpty());
    }


    @Test
    void testChatMemory() {
        // 固定一个会话 ID
        String chatId = "love-test-001";

        // 第一次对话
        loveApp.doChat(
                "你好，我叫yang，我喜欢的人叫凉。",
                chatId
        );

        // 第二次对话
        loveApp.doChat(
                "你还记得我叫什么，以及我喜欢的人叫什么吗？",
                chatId
        );
    }



    @Test
    void testReplyToGreeting() {
        String chatId = UUID.randomUUID().toString();
        String message = "你好，我叫小杨。最近我们经常因为周末安排吵架，我该怎么沟通？";

        String reply = loveApp.replyToGreeting(message, chatId);

        System.out.println("AI 回复：" + reply);
        assertNotNull(reply);
        assertTrue(reply.contains("小杨"), "回复应该包含提取出的用户名");
    }


    @Test
    void testReplyToGreeting_En() {
        String chatId = UUID.randomUUID().toString();
        String message = "hello! My name is yang. I like a girl! How can I get her?";

        String reply = loveApp.replyToGreeting(message, chatId);

        System.out.println("AI 回复：" + reply);
        assertNotNull(reply);
        assertTrue(reply.contains("yang"), "回复应该包含提取出的用户名");
    }

    @Test
    void doChatWithRag() {
        String chatId = UUID.randomUUID().toString();
        String message="我已经结婚了，但是婚后关系不太亲密，怎么办？";
        String answer =  loveApp.doChatWithRag(message, chatId,null,null);
        Assertions.assertNotNull(answer);

    }

    @Test
    void doChatWithRagCloud() {

        String chatId = UUID.randomUUID().toString();
        String message="我已经结婚了，但是婚后关系不太亲密，怎么办？";
        String answer =  loveApp.doChatWithRagCloud(message, chatId);
        Assertions.assertNotNull(answer);
    }
}