package com.newsai.news_synthezier.generativeai.config;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiModelConfig {

    private ChatClient.Builder clientBuilder;

    public AiModelConfig(ChatClient.Builder clientBuilder) {
        this.clientBuilder = clientBuilder;
    }

    @Bean
    ChatClient customizeChatClient(ChatClient.Builder clientBuilder){
        return clientBuilder.defaultSystem("You are a helpful and intelligent AI assistant.").build();

    }



}
