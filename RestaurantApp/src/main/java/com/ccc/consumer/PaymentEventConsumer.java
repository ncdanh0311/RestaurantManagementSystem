package com.ccc.consumer;

import com.ccc.dto.ChefNotificationDto;
import com.ccc.dto.PaymentEventDto;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventConsumer {
    private final SimpMessagingTemplate messagingTemplate;

    public PaymentEventConsumer(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @RabbitListener(queues = "q.payment.send_email")
    public void handleSendEmail(PaymentEventDto event) {
        System.out.println("[Email] Sending receipt for order: " + event.getOrderId());
    }

    @RabbitListener(queues = "q.payment.notify_chef")
    public void handleNotifyChef(PaymentEventDto event) {
        String message = event.getNotificationMessage() != null
                ? event.getNotificationMessage()
                : "Don hang " + event.getOrderId() + " da thanh toan xong.";

        ChefNotificationDto notification = ChefNotificationDto.builder()
                .type("NEW_ORDER")
                .orderId(event.getOrderId())
                .message(message)
                .build();
        messagingTemplate.convertAndSend("/topic/chef/orders", notification);
        System.out.println("[Chef] WebSocket notification sent for order: " + event.getOrderId());
    }

    @RabbitListener(queues = "q.payment.analytics")
    public void handleAnalytics(PaymentEventDto event) {
        System.out.println("[Revenue] Order " + event.getOrderId()
                + " processed with amount: " + event.getAmount());
    }
}
