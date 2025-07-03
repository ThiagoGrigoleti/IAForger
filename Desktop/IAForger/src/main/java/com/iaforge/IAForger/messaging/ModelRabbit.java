package com.iaforge.IAForger.messaging;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelRabbitConfig {
    
    public static final String QUEUE_NAME = "model.training.queue";
    public static final String EXCHANGE_NAME = "model.training.exchange";
    public static final String ROUTING_KEY = "model.training.routing.key";
    
    @Bean
    public Queue modelTrainingQueue() {
        return QueueBuilder.durable(QUEUE_NAME).build();
    }
    
    @Bean
    public TopicExchange modelTrainingExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }
    
    @Bean
    public Binding binding(Queue modelTrainingQueue, TopicExchange modelTrainingExchange) {
        return BindingBuilder.bind(modelTrainingQueue).to(modelTrainingExchange).with(ROUTING_KEY);
    }
    
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
    
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}
