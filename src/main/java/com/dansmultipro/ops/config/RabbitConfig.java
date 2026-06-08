package com.dansmultipro.ops.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String EMAIL_EX_REG = "email.notification.exchange.reg";
    public static final String EMAIL_QUEUE_REG = "email.notification.queue.reg";
    public static final String EMAIL_ROUTING_KEY_REG = "email.notification.key.reg";

    //create transaction
    public static final String EMAIL_EX_CRT = "email.notification.exchange.crt";
    public static final String EMAIL_QUEUE_CRT = "email.notification.queue.crt";
    public static final String EMAIL_ROUTING_KEY_CRT = "email.notification.key.crt";

    //update transaction
    public static final String EMAIL_EX_UPT = "email.notification.exchange.upt";
    public static final String EMAIL_QUEUE_UPT = "email.notification.queue.upt";
    public static final String EMAIL_ROUTING_KEY_UPT = "email.notification.key.upt";

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public DirectExchange emailExchangeReg() {
        return new DirectExchange(EMAIL_EX_REG);
    }

    @Bean
    public DirectExchange emailExchangeCrt() {
        return new DirectExchange(EMAIL_EX_CRT);
    }

    @Bean
    public DirectExchange emailExchangeUpt() {
        return new DirectExchange(EMAIL_EX_UPT);
    }

    @Bean
    public Queue emailQueueReg() {
        return QueueBuilder.durable(EMAIL_QUEUE_REG).build();
    }

    @Bean
    public Queue emailQueueCrt() {
        return QueueBuilder.durable(EMAIL_QUEUE_CRT).build();
    }

    @Bean
    public Queue emailQueueUpt() {
        return QueueBuilder.durable(EMAIL_QUEUE_UPT).build();
    }

    @Bean
    public Binding emailBindingReg() {
        return BindingBuilder.bind(emailQueueReg())
                .to(emailExchangeReg())
                .with(EMAIL_ROUTING_KEY_REG);
    }

    @Bean
    public Binding emailBindingCrt() {
        return BindingBuilder.bind(emailQueueCrt())
                .to(emailExchangeCrt())
                .with(EMAIL_ROUTING_KEY_CRT);
    }

    @Bean
    public Binding emailBindingUpt() {
        return BindingBuilder.bind(emailQueueUpt())
                .to(emailExchangeUpt())
                .with(EMAIL_ROUTING_KEY_UPT);
    }
}
