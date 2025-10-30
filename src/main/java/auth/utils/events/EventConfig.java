package auth.utils.events;


import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EventConfig {
    public static final String DIRECT_EXCHANGE = "direct-exchange";

    public static final String AUDIT_PROCESSED_QUEUE = "audit-processed-queue";
    public static final String ROUTING_KEY_AUDIT_PROCESSED = "audit.processed";

    public static final String AUDIT_USER_CREATED_QUEUE = "audit-user_created-queue";
    public static final String ROUTING_KEY_AUDIT_USER_CREATED = "audit.user.created";

    public static final String AUDIT_EVENT_QUEUE = "audit_event_queue";
    public static final String ROUTING_KEY_AUDIT_EVENT_QUEUE = "key_audit_event";

    public static final String PASSWORD_EVENT_QUEUE = "password_event_queue";
    public static final String ROUTING_KEY_PASSWORD_EVENT_QUEUE = "key_password_event_queue";

    @Bean
    public DirectExchange directExchange() {
        return new DirectExchange(DIRECT_EXCHANGE);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(final ConnectionFactory connectionFactory) {
        final var rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(producerJackson2MessageConverter());
        return rabbitTemplate;
    }

    @Bean
    public Jackson2JsonMessageConverter producerJackson2MessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    // ========CREATE QUEUE=========
    @Bean
    public Queue auditProcessedQueue() {
        return new Queue(AUDIT_PROCESSED_QUEUE);
    }

    @Bean
    public Queue auditUserCreatedQueue() {
        return new Queue(AUDIT_USER_CREATED_QUEUE);
    }

    @Bean
    public Queue auditEventQueue() {
        return new Queue(AUDIT_EVENT_QUEUE);
    }

    @Bean
    public Queue passwordEventQueue() {
        return new Queue(PASSWORD_EVENT_QUEUE);
    }

    @Bean
    public Binding auditProcessedBinding() {
        return BindingBuilder.bind(auditProcessedQueue())
                .to(directExchange())
                .with(ROUTING_KEY_AUDIT_PROCESSED);
    }

    // ========BIND QUEUE=========

    @Bean
    public Binding auditUserCreatedBinding() {
        return BindingBuilder.bind(auditUserCreatedQueue())
                .to(directExchange())
                .with(ROUTING_KEY_AUDIT_USER_CREATED);
    }

    @Bean
    public Binding auditEventBinding() {
        return BindingBuilder.bind(auditEventQueue())
                .to(directExchange())
                .with(ROUTING_KEY_AUDIT_EVENT_QUEUE);
    }

    @Bean
    public Binding passwordEventBinding() {
        return BindingBuilder.bind(passwordEventQueue())
                .to(directExchange())
                .with(ROUTING_KEY_PASSWORD_EVENT_QUEUE);
    }
}
