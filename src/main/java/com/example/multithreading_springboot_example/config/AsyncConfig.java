package com.example.multithreading_springboot_example.config;

import com.example.multithreading_springboot_example.util.ConstantValues;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@EnableAsync
public class AsyncConfig {
//   @Bean
//    public TaskExecutor taskExecutor(){
//        ThreadPoolTaskExecutor threadPoolExecutor= new ThreadPoolTaskExecutor();
//        threadPoolExecutor.setCorePoolSize(2);
//        threadPoolExecutor.setMaxPoolSize(5);
//        threadPoolExecutor.setThreadNamePrefix("Asyncjson-");
//        threadPoolExecutor.initialize();
//        return threadPoolExecutor;
//    }
@Bean
public TaskExecutor taskExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

    int batchSize = ConstantValues.NO_OF_MESSAGES;
    int cores = Runtime.getRuntime().availableProcessors(); // CPU cores

    // Core threads = min(cores, batchSize)
    executor.setCorePoolSize(Math.min(cores, batchSize));

    // Max threads = min(batchSize, cores * 2)
    executor.setMaxPoolSize(Math.min(batchSize, cores * 2));

    executor.setQueueCapacity(batchSize * 2); // hold extra
    executor.setThreadNamePrefix("Asyncjson-");
    executor.initialize();

    return executor;
}

}
