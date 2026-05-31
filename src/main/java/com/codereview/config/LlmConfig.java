package com.codereview.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LlmConfig {

    @Bean
    public ChatClient groqChatClient(OpenAiChatModel model) {
        return ChatClient.builder(model)
                .defaultSystem("""
                You are an expert code reviewer.
                Respond ONLY with valid JSON.
                Never include markdown or explanations outside the JSON.
                """)
                .build();
    }
}