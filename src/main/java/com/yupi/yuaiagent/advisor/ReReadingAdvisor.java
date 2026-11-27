    package com.yupi.yuaiagent.advisor;

    import org.springframework.ai.chat.client.ChatClientRequest;
    import org.springframework.ai.chat.client.ChatClientResponse;
    import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
    import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
    import org.springframework.ai.chat.prompt.PromptTemplate;

    import java.util.Map;

    /**
     * 自定义Re2拦截器
     * 用于增强大模型的推理能力
     */
    public class ReReadingAdvisor implements BaseAdvisor {

    //    BaseAdvisor 已经为你提供了 adviseCall() 和 adviseStream() 的默认实现，会自动调用 before()、后续责任链和 after()，所以你不用像之前的 MyLoggerAdvisor 一样分别实现两种调用逻辑。

        private static final String DEFAULT_RE2_ADVISE_TEMPLATE = """
                {re2_input_query}
                Read the question again: {re2_input_query}
                """;

        private final String re2AdviseTemplate;

        private int order = 0;

        public ReReadingAdvisor() {
            this(DEFAULT_RE2_ADVISE_TEMPLATE);
        }

        public ReReadingAdvisor(String re2AdviseTemplate) {
            this.re2AdviseTemplate = re2AdviseTemplate;
        }

        /**
         * 执行请求前,改写prompt
         *
         * @param chatClientRequest
         * @param advisorChain
         * @return
         */
        @Override
        public ChatClientRequest before(ChatClientRequest chatClientRequest, AdvisorChain advisorChain) { // <1>
            String augmentedUserText = PromptTemplate.builder()
                    .template(this.re2AdviseTemplate)
                        .variables(Map.of("re2_input_query", chatClientRequest.prompt().getUserMessage().getText()))
                    .build()
                    .render();

            return chatClientRequest.mutate()
                    .prompt(chatClientRequest.prompt().augmentUserMessage(augmentedUserText))
                    .build();
        }

        @Override
        public ChatClientResponse after(ChatClientResponse chatClientResponse, AdvisorChain advisorChain) {
            return chatClientResponse;
        }

        @Override
        public int getOrder() {
            return this.order;
        }

        public ReReadingAdvisor withOrder(int order) {
            this.order = order;
            return this;
        }

    }