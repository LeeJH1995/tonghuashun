package com.smartstock.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

@Configuration
public class AIConfig {

    @Value("${spring.ai.openai.api-key:}")
    private String apiKey;

    @Value("${spring.ai.openai.base-url:https://api.deepseek.com}")
    private String baseUrl;

    @Bean
    public ChatClient chatClient() {
        // 如果没有配置 API Key，创建一个空的 ChatClient，实际调用时会报错
        if (!StringUtils.hasText(apiKey)) {
            throw new IllegalStateException(
                "DeepSeek API key must be set. " +
                "Use environment variable: DEEPSEEK_API_KEY " +
                "or spring.ai.openai.api-key property"
            );
        }

        OpenAiApi openAiApi = new OpenAiApi(baseUrl, apiKey);
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .withModel("deepseek-chat")
                .withTemperature(0.7)
                .withMaxTokens(2000)
                .build();

        OpenAiChatModel chatModel = new OpenAiChatModel(openAiApi, options);

        return ChatClient.builder(chatModel)
                .defaultSystem("你是一位专业的A股分析师，擅长技术面和基本面分析。请客观、理性地分析，风险提示优先。分析仅供参考，不构成投资建议。")
                .build();
    }
}
