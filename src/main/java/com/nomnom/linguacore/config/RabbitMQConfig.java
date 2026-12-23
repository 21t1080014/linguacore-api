package com.nomnom.linguacore.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMQConfig {
    public static final String AI_TASK_QUEUE = "ai.task.queue";

    @Bean
    public Queue aiTaskQueue(){
        return new Queue(AI_TASK_QUEUE, true);
    }
}
