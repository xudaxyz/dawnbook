package com.dawnbook.xxd.config;

import com.dawnbook.xxd.dto.NotificationMessageDTO;
import org.jetbrains.annotations.NotNull;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.MessageConversionException;
import org.springframework.amqp.support.converter.MessageConverter;

import java.util.HashMap;
import java.util.Map;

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

    /**
     * 配置Jackson ObjectMapper
     */
    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    /**
     * 配置自定义JSON消息转换器,允许反序列化指定的类
     */
    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new MessageConverter() {
            // 类型映射关系,使用简单的类型标识映射到完整的类名
            private final Map<String, Class<?>> typeMappings = new HashMap<>();

            // 初始化类型映射
            {
                String notificationSimpleName = NotificationMessageDTO.class.getSimpleName().toLowerCase();
                typeMappings.put(notificationSimpleName, NotificationMessageDTO.class);
                // 可以根据需要添加更多消息类型映射
            }

            @NotNull
            @Override
            public Message toMessage(@NotNull Object object, @NotNull MessageProperties messageProperties) throws MessageConversionException {
                try {
                    byte[] bytes = objectMapper.writeValueAsBytes(object);
                    messageProperties.setContentType(MessageProperties.CONTENT_TYPE_JSON);

                    // 设置消息类型标识
                    String simpleTypeName = object.getClass().getSimpleName().toLowerCase();
                    messageProperties.getHeaders().put("message-type", simpleTypeName);

                    return new Message(bytes, messageProperties);
                } catch (Exception e) {
                    throw new MessageConversionException("Failed to convert object to JSON message", e);
                }
            }

            @NotNull
            @Override
            public Object fromMessage(@NotNull Message message) throws MessageConversionException {
                try {
                    // 获取消息类型标识
                    Object typeKeyObj = message.getMessageProperties().getHeaders().get("message-type");
                    if (typeKeyObj == null) {
                        throw new MessageConversionException("Missing message-type header in message");
                    }

                    String typeKey = typeKeyObj.toString();

                    // 根据类型标识获取目标类
                    Class<?> targetClass = typeMappings.get(typeKey);
                    if (targetClass == null) {
                        throw new MessageConversionException("Unknown message type: " + typeKey);
                    }

                    // 反序列化JSON消息
                    return objectMapper.readValue(message.getBody(), targetClass);
                } catch (Exception e) {
                    throw new MessageConversionException("Failed to convert JSON message to object", e);
                }
            }
        };
    }

    /**
     * 配置监听器容器工厂,使用自定义的消息转换器
     */
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory, MessageConverter jsonMessageConverter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter);
        return factory;
    }

    /**
     * 配置RabbitTemplate,使用自定义的消息转换器
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter jsonMessageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter);
        rabbitTemplate.setExchange(MESSAGE_EXCHANGE);
        rabbitTemplate.setRoutingKey(MESSAGE_ROUTING_KEY);
        return rabbitTemplate;
    }
}