package com.ccc.service;

import com.ccc.dto.ChefNotificationDto;
import com.ccc.dto.PaymentEventDto;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventPublisher {
    private static final String PAYMENT_SUCCESS_EXCHANGE = "ex.payment_success";

    private final RabbitTemplate rabbitTemplate;
    private final SimpMessagingTemplate messagingTemplate;
    private final boolean rabbitMqEnabled;

    public PaymentEventPublisher(
            RabbitTemplate rabbitTemplate,
            SimpMessagingTemplate messagingTemplate,
            @Value("${rabbitmq.auto-startup:false}") boolean rabbitMqEnabled) {
        this.rabbitTemplate = rabbitTemplate;
        this.messagingTemplate = messagingTemplate;
        this.rabbitMqEnabled = rabbitMqEnabled;
    }

    public void publish(PaymentEventDto event) {
        if (!rabbitMqEnabled) {
            notifyChefDirectly(event);
            return;
        }

        rabbitTemplate.convertAndSend(PAYMENT_SUCCESS_EXCHANGE, "", event);
    }

    private void notifyChefDirectly(PaymentEventDto event) {
        String message = event.getNotificationMessage() != null
                ? event.getNotificationMessage()
                : "Don hang " + event.getOrderId() + " da thanh toan xong.";

        ChefNotificationDto notification = ChefNotificationDto.builder()
                .type("NEW_ORDER")
                .orderId(event.getOrderId())
                .message(message)
                .build();
        messagingTemplate.convertAndSend("/topic/chef/orders", notification);
    }
}
