package io.munkush.app.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class BotExecutorConfig {

    @Bean
    public ExecutorService telegramExecutor() {
        return Executors.newFixedThreadPool(50);
    }
}