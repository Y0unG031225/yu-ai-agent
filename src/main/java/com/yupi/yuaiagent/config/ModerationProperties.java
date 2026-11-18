package com.yupi.yuaiagent.config;


import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;


@ConfigurationProperties(prefix = "app.moderation")
public record ModerationProperties(List<String> bannedWords) {
    public ModerationProperties {
        bannedWords = bannedWords == null ? List.of() : bannedWords.stream()
                .map(String::strip)
                .filter(word -> !word.isEmpty())
                .toList();
    }
}
