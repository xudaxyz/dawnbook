package com.dawnbook.xxd.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ配置类
 * 设置队列、交换机和绑定关系
 */
@Configuration
public class RabbitMQConfig {
    
    // 交换机名称
    public static final String MESSAGE_EXCHANGE = "message.exchange";
    
    // 队列名称
    public static final String MESSAGE_QUEUE = "message.queue";
    
    // 路由键
    public static final String MESSAGE_ROUTING_KEY = "message.routing.key";
    
    /**
     * 创建直接交换机
     */
    @Bean
    public DirectExchange messageExchange() {
        return new DirectExchange(MESSAGE_EXCHANGE, true, false);
    }
    
    /**
     * 创建消息队列
     */
    @Bean
    public Queue messageQueue() {
        return new Queue(MESSAGE_QUEUE, true, false, false);
    }
    
    /**
     * 绑定队列到交换机
     */
    @Bean
    public Binding messageBinding(Queue messageQueue, DirectExchange messageExchange) {
        return BindingBuilder.bind(messageQueue)
                .to(messageExchange)
                .with(MESSAGE_ROUTING_KEY);
    }
}