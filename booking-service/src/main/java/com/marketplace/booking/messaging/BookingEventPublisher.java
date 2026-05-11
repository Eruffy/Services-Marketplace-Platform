package com.marketplace.booking.messaging;

import com.marketplace.booking.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class BookingEventPublisher {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    
    public void publishBookingConfirmed(Map<String, Object> bookingDetails) {
        bookingDetails.put("eventType", "BOOKING_CONFIRMED");
        rabbitTemplate.convertAndSend(RabbitMQConfig.BOOKING_EXCHANGE, "", bookingDetails);
        System.out.println("[RabbitMQ] Published BOOKING_CONFIRMED event: " + bookingDetails);
    }

    
    public void publishBookingRejected(Map<String, Object> bookingDetails) {
        bookingDetails.put("eventType", "BOOKING_REJECTED");
        rabbitTemplate.convertAndSend(RabbitMQConfig.BOOKING_EXCHANGE, "", bookingDetails);
        System.out.println("[RabbitMQ] Published BOOKING_REJECTED event: " + bookingDetails);
    }

    
    public void publishPaymentFailed(Map<String, Object> paymentDetails) {
        paymentDetails.put("eventType", "PAYMENT_FAILED");
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.PAYMENTS_EXCHANGE,
            RabbitMQConfig.PAYMENT_FAILED_KEY,
            paymentDetails
        );
        System.out.println("[RabbitMQ] Published PAYMENT_FAILED event to admin: " + paymentDetails);
    }
}
