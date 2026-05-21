package com.backandwhite.infrastructure.message.kafka.consumer;

import com.backandwhite.application.usecase.CustomerUseCase;
import com.backandwhite.application.usecase.ProfileUseCase;
import com.backandwhite.common.constants.AppConstants;
import com.backandwhite.core.kafka.avro.CustomerRegisteredEvent;
import com.backandwhite.core.kafka.avro.LoyaltyPointsEarnedEvent;
import com.backandwhite.core.kafka.avro.OrderCreatedEvent;
import com.backandwhite.core.kafka.avro.OrderDeliveredEvent;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Consumes events to build and enrich customer profiles: - customer.registered
 * → auto-create UserProfile - order.created → track order counts -
 * order.delivered → update last order date
 */
@Log4j2
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "spring.kafka.enabled", havingValue = "true")
public class UserDetailEventConsumerService {

    private final ProfileUseCase profileUseCase;
    private final CustomerUseCase customerUseCase;

    @KafkaListener(topics = AppConstants.KAFKA_TOPIC_CUSTOMER_REGISTERED, groupId = AppConstants.KAFKA_GROUP_USERDETAIL, containerFactory = "avroKafkaListenerContainerFactory")
    public void onCustomerRegistered(CustomerRegisteredEvent event) {
        String userId = str(event.getUserId());
        String email = str(event.getEmail());
        String firstName = str(event.getFirstName());
        String lastName = str(event.getLastName());
        log.info("::> Received customer.registered: userId={}, email={}", userId, email);
        try {
            profileUseCase.getOrCreate(userId);
            // Propagate identity fields from auth → userdetail so the storefront
            // can pre-fill checkout (email/phone) and the profile page right
            // after signup, instead of showing blank fields until the user
            // edits their profile manually. Form-login already arrives with
            // these populated; this branch closes the gap for Google / X /
            // any future social provider.
            if (email != null && !email.isBlank()) {
                profileUseCase.syncIdentity(userId, firstName, lastName, null, email);
            }
            log.info("::> UserProfile auto-created for userId={}", userId);
        } catch (Exception e) {
            log.error("::> Failed to auto-create profile for userId={}: {}", userId, e.getMessage(), e);
        }
    }

    @KafkaListener(topics = AppConstants.KAFKA_TOPIC_ORDER_CREATED, groupId = AppConstants.KAFKA_GROUP_USERDETAIL, containerFactory = "avroKafkaListenerContainerFactory")
    public void onOrderCreated(OrderCreatedEvent event) {
        String userId = str(event.getUserId());
        String orderId = str(event.getOrderId());
        log.info("::> Received order.created in userdetail: orderId={}, userId={}", orderId, userId);
        try {
            CharSequence totalAmountCs = event.getTotalAmount();
            BigDecimal total = totalAmountCs != null ? new BigDecimal(totalAmountCs.toString()) : BigDecimal.ZERO;
            profileUseCase.incrementOrderMetrics(userId, total);
        } catch (Exception e) {
            log.error("::> Failed to update order metrics for userId={}: {}", userId, e.getMessage(), e);
        }
    }

    @KafkaListener(topics = AppConstants.KAFKA_TOPIC_ORDER_DELIVERED, groupId = AppConstants.KAFKA_GROUP_USERDETAIL, containerFactory = "avroKafkaListenerContainerFactory")
    public void onOrderDelivered(OrderDeliveredEvent event) {
        String userId = str(event.getUserId());
        String orderId = str(event.getOrderId());
        log.info("::> Received order.delivered in userdetail: orderId={}, userId={}", orderId, userId);
        try {
            String tsStr = str(event.getTimestamp());
            Instant deliveredAt = (tsStr != null && !tsStr.isBlank()) ? Instant.parse(tsStr) : Instant.now();
            profileUseCase.updateLastOrderDate(userId, deliveredAt);
        } catch (Exception e) {
            log.error("::> Failed to update lastOrderDate for userId={}: {}", userId, e.getMessage(), e);
        }
    }

    @KafkaListener(topics = AppConstants.KAFKA_TOPIC_LOYALTY_POINTS_EARNED, groupId = AppConstants.KAFKA_GROUP_USERDETAIL, containerFactory = "avroKafkaListenerContainerFactory")
    public void onLoyaltyPointsEarned(LoyaltyPointsEarnedEvent event) {
        String userId = str(event.getUserId());
        int totalPoints = event.getTotalPoints();
        log.info("::> Received loyalty.points.earned in userdetail: userId={}, earned={}, total={}, tier={}", userId,
                event.getPointsEarned(), totalPoints, str(event.getTier()));
        try {
            profileUseCase.updateLoyaltyPoints(userId, totalPoints);
        } catch (Exception e) {
            log.error("::> Failed to update loyalty points for userId={}: {}", userId, e.getMessage(), e);
        }
    }

    private String str(CharSequence cs) {
        return cs != null ? cs.toString() : null;
    }
}
