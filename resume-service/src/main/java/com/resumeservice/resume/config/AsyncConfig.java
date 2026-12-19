package com.resumeservice.resume.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Configuration for asynchronous task execution in Resume Service.
 * Configures a custom ThreadPoolTaskExecutor for async background generation jobs.
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    /**
     * Custom executor for resume generation background tasks.
     *
     * @return the task executor
     */
    @Bean(name = "resumeGenerationExecutor")
    public Executor resumeGenerationExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("ResumeGeneration-");
        executor.initialize();
        return executor;
    }
}
