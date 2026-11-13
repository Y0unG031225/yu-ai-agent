package com.yupi.yuaiagent.demo.invoke;

import dev.langchain4j.community.model.dashscope.QwenChatModel;

public class LangChainAiInvoke {

    public static void main(String[] args) {
        QwenChatModel qwenChatModel = QwenChatModel.builder()
                .apiKey(TestApiKey.API_KEY)
                .modelName("qwen3.8-flash")
                .build();

        String answer = qwenChatModel.chat("我是Asahi，这是我学习的AI-AGENT的项目！");
        System.out.println(answer);
    }
}
