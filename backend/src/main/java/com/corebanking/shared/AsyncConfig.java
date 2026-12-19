package com.corebanking.shared;

import java.util.concurrent.Executor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean(name = "fraudDetectionExecutor")
    public Executor fraudDetectionExecutor() {
        return _executor("fraud-", 2, 4, 100);
    }

    @Bean(name = "fileExportExecutor")
    public Executor fileExportExecutor() {
        return _executor("file-export-", 2, 4, 20);
    }

    private ThreadPoolTaskExecutor _executor(
            String prefix,
            int corePoolSize,
            int maxPoolSize,
            int queueCapacity) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix(prefix);
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }
}
