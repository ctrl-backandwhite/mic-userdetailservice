package com.backandwhite.infrastructure.message.kafka.consumer;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.backandwhite.application.usecase.CustomerUseCase;
import com.backandwhite.application.usecase.ProfileUseCase;
import com.backandwhite.core.kafka.avro.CustomerRegisteredEvent;
import com.backandwhite.core.kafka.avro.LoyaltyPointsEarnedEvent;
import com.backandwhite.core.kafka.avro.OrderCreatedEvent;
import com.backandwhite.core.kafka.avro.OrderDeliveredEvent;
import com.backandwhite.domain.model.UserProfile;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserDetailEventConsumerServiceTest {

    @Mock
    private ProfileUseCase profileUseCase;

    @Mock
    private CustomerUseCase customerUseCase;

    @InjectMocks
    private UserDetailEventConsumerService consumer;

    // ── customer.registered ────────────────────────────────────────────────

    @Test
    void onCustomerRegistered_callsGetOrCreate() {
        CustomerRegisteredEvent event = CustomerRegisteredEvent.newBuilder().setUserId("u1").setEmail("e@e.com")
                .setFirstName("Ada").setLastName("L").setTimestamp("2026-01-01T00:00:00Z").build();
        when(profileUseCase.getOrCreate("u1")).thenReturn(UserProfile.builder().userId("u1").build());

        consumer.onCustomerRegistered(event);

        verify(profileUseCase).getOrCreate("u1");
    }

    @Test
    void onCustomerRegistered_swallowsException() {
        CustomerRegisteredEvent event = CustomerRegisteredEvent.newBuilder().setUserId("u1").setEmail("e@e.com")
                .setFirstName("Ada").setLastName("L").setTimestamp("2026-01-01T00:00:00Z").build();
        when(profileUseCase.getOrCreate("u1")).thenThrow(new RuntimeException("boom"));

        assertThatCode(() -> consumer.onCustomerRegistered(event)).doesNotThrowAnyException();
    }

    // ── order.created ──────────────────────────────────────────────────────

    private OrderCreatedEvent orderCreated(String total) {
        return OrderCreatedEvent.newBuilder().setOrderId("o1").setUserId("u1").setEmail("e@e.com")
                .setOrderReference("ORD-1").setTotalAmount(total).setCurrency("USD").setStatus("PENDING")
                .setItemCount(2).setShippingAddressId("addr-1").setTimestamp("2026-01-01T00:00:00Z").build();
    }

    @Test
    void onOrderCreated_incrementsMetrics() {
        consumer.onOrderCreated(orderCreated("99.99"));
        verify(profileUseCase).incrementOrderMetrics("u1", new BigDecimal("99.99"));
    }

    @Test
    void onOrderCreated_nullTotal_usesZero() {
        OrderCreatedEvent event = orderCreated("0");
        event.setTotalAmount(null);
        consumer.onOrderCreated(event);
        verify(profileUseCase).incrementOrderMetrics("u1", BigDecimal.ZERO);
    }

    @Test
    void onOrderCreated_invalidNumber_swallowsException() {
        OrderCreatedEvent event = orderCreated("not-a-number");
        assertThatCode(() -> consumer.onOrderCreated(event)).doesNotThrowAnyException();
    }

    @Test
    void onOrderCreated_useCaseThrows_isSwallowed() {
        doThrow(new RuntimeException("boom")).when(profileUseCase).incrementOrderMetrics(any(), any());
        assertThatCode(() -> consumer.onOrderCreated(orderCreated("10.00"))).doesNotThrowAnyException();
    }

    // ── order.delivered ────────────────────────────────────────────────────

    private OrderDeliveredEvent orderDelivered(String ts) {
        return OrderDeliveredEvent.newBuilder().setOrderId("o1").setUserId("u1").setEmail("e@e.com")
                .setOrderReference("ORD-1").setTotalAmount("10.00").setTimestamp(ts).build();
    }

    @Test
    void onOrderDelivered_parsesTimestamp() {
        consumer.onOrderDelivered(orderDelivered("2026-04-29T10:00:00Z"));
        verify(profileUseCase).updateLastOrderDate("u1", Instant.parse("2026-04-29T10:00:00Z"));
    }

    @Test
    void onOrderDelivered_blankTimestamp_usesNow() {
        consumer.onOrderDelivered(orderDelivered(""));
        verify(profileUseCase).updateLastOrderDate(eq("u1"), any(Instant.class));
    }

    @Test
    void onOrderDelivered_nullTimestamp_usesNow() {
        OrderDeliveredEvent event = orderDelivered("2026-01-01T00:00:00Z");
        event.setTimestamp(null);
        consumer.onOrderDelivered(event);
        verify(profileUseCase).updateLastOrderDate(eq("u1"), any(Instant.class));
    }

    @Test
    void onOrderDelivered_invalidTimestamp_swallowsException() {
        assertThatCode(() -> consumer.onOrderDelivered(orderDelivered("not-an-instant"))).doesNotThrowAnyException();
    }

    // ── loyalty.points.earned ──────────────────────────────────────────────

    private LoyaltyPointsEarnedEvent loyalty(int total) {
        return LoyaltyPointsEarnedEvent.newBuilder().setUserId("u1").setOrderId("o1").setPointsEarned(50)
                .setTotalPoints(total).setTier("GOLD").setTimestamp("2026-01-01T00:00:00Z").build();
    }

    @Test
    void onLoyaltyPointsEarned_callsUpdate() {
        consumer.onLoyaltyPointsEarned(loyalty(500));
        verify(profileUseCase).updateLoyaltyPoints("u1", 500);
        verifyNoInteractions(customerUseCase);
    }

    @Test
    void onLoyaltyPointsEarned_useCaseThrows_isSwallowed() {
        doThrow(new RuntimeException("boom")).when(profileUseCase).updateLoyaltyPoints(any(), eq(500));
        assertThatCode(() -> consumer.onLoyaltyPointsEarned(loyalty(500))).doesNotThrowAnyException();
    }
}
