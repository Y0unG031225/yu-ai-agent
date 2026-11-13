package com.yupi.yuaiagent.app;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
class LoveAppTest {


    @Resource
    private LoveApp loveApp;

    @Test
    void testChat() {
        String chatId = UUID.randomUUID().toString();
        //第一轮
        String message = "你好，我是yang!";
        String answer = loveApp.doChat(message, chatId);
        //第二轮
        message = "我想让另一半(她的名字叫凉)更爱我";
        answer = loveApp.doChat(message, chatId);
        Assertions.assertNotNull(answer);
        //第三轮

        message = "我的另一半叫什么来着，刚才跟你说过";
        answer = loveApp.doChat(message, chatId);
        Assertions.assertNotNull(answer);
    }

    @Test
    void doChatWithReport(){
        String chatId = UUID.randomUUID().toString();
        //第一轮
        String message = "你好，我是yang,我想让另一半(凉)更爱我，但我不知道怎么做";
        LoveApp.LoveReport loveReport = loveApp.doChatWithReport(message, chatId);
        Assertions.assertNotNull(loveReport);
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
}