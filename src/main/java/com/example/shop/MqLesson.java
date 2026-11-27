package com.example.shop;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
@Configuration @Profile("mq")
public class MqLesson {
    @Bean DirectExchange orderExchange() { return new DirectExchange("course.orders",true,false); }
    @Bean DirectExchange deadExchange() { return new DirectExchange("course.dead",true,false); }
    @Bean Queue notificationQueue() { return QueueBuilder.durable("course.notifications")
        .deadLetterExchange("course.dead").deadLetterRoutingKey("failed").build(); }
    @Bean Queue deadQueue() { return QueueBuilder.durable("course.dead.notifications").build(); }
    @Bean Binding notificationBinding() { return BindingBuilder.bind(notificationQueue()).to(orderExchange()).with("created"); }
    @Bean Binding deadBinding() { return BindingBuilder.bind(deadQueue()).to(deadExchange()).with("failed"); }

    public record OrderEvent(@NotBlank String eventId,@NotBlank String orderId) {}
    @RestController @Profile("mq")
    public static class Publisher {
        private final RabbitTemplate rabbit;
        private final ObjectMapper json;
        private final OrderService orders;
        public Publisher(RabbitTemplate rabbit,ObjectMapper json,OrderService orders) {
            this.rabbit=rabbit; this.json=json; this.orders=orders;
        }
        @PostMapping("/demo/messages") @ResponseStatus(org.springframework.http.HttpStatus.ACCEPTED)
        public OrderEvent send(@Valid @RequestBody OrderEvent event) throws Exception {
            orders.find(event.orderId());
            rabbit.convertAndSend("course.orders","created",json.writeValueAsString(event),message -> {
                message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                return message;
            });
            return event;
        }
    }
    @org.springframework.stereotype.Service @Profile("mq")
    public static class Consumer {
        private final ObjectMapper json;
        private final NotificationMapper notifications;
        public Consumer(ObjectMapper json,NotificationMapper notifications) { this.json=json; this.notifications=notifications; }
        @RabbitListener(queues="course.notifications") @Transactional
        public void consume(String body) throws Exception {
            OrderEvent event=json.readValue(body,OrderEvent.class);
            if (event.eventId()==null || event.eventId().isBlank() || event.orderId()==null || event.orderId().isBlank()) {
                throw new IllegalArgumentException("事件字段缺失");
            }
            notifications.insertOnce(event.eventId(),event.orderId());
        }
    }
}
