package com.yupi.yuaiagent.demo.invoke;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

/**
 * http方式调用
 * 调用 qwen3.8-flash 多模态接口（DashScope 原生 API）
 */
public class HttpAiInvoke {

    private static final String API_URL =
            "https://ws-n8udsz3h8ptu0xe5.cn-beijing.maas.aliyuncs.com/api/v1/services/aigc/multimodal-generation/generation";

    private static final String IMAGE_URL =
            "https://help-static-aliyun-doc.aliyuncs.com/file-manage-files/zh-CN/20241022/emyrja/dog_and_girl.jpeg";

    public static void main(String[] args) {
        // 建议从环境变量读，避免把 key 写死进代码
        String apiKey = TestApiKey.API_KEY;
        String answer = askImage(apiKey, "你是谁");
        System.out.println(answer);
    }

    /**
     * @param apiKey   百炼 API Key
     *                 图片地址（公网可访问，或用 base64）
     * @param question 提问文本
     * @return 模型返回的文本
     */
    public static String askImage(String apiKey, String question) {
        // 1. 构造 content 数组：图片 + 文本
        JSONArray content = JSONUtil.createArray()
                .put(JSONUtil.createObj().set("text", question));

        // 2. 构造 message
        JSONObject message = JSONUtil.createObj()
                .set("role", "user")
                .set("content", content);

        // 3. 构造整个请求体
        JSONObject body = JSONUtil.createObj()
                .set("model", "qwen3.8-flash")
                .set("input", JSONUtil.createObj()
                        .set("messages", JSONUtil.createArray().put(message)));

        // 4. 发请求（try-with-resources 自动释放连接）
        try (HttpResponse response = HttpRequest.post(API_URL)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(body.toString())
                .timeout(60 * 1000)
                .execute()) {

            String result = response.body();
            if (!response.isOk()) {
                throw new RuntimeException("调用失败，HTTP " + response.getStatus() + "：" + result);
            }

            // 5. 解析返回：output.choices[0].message.content[0].text
            return JSONUtil.parseObj(result)
                    .getByPath("output.choices[0].message.content[0].text", String.class);
        }
    }
}
