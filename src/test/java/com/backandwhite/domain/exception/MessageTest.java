package com.backandwhite.domain.exception;

import static org.assertj.core.api.Assertions.assertThat;

import com.backandwhite.common.exception.BusinessException;
import com.backandwhite.common.exception.EntityNotFoundException;
import org.junit.jupiter.api.Test;

class MessageTest {

    @Test
    void enumValues_exposed() {
        assertThat(Message.values()).isNotEmpty();
        assertThat(Message.valueOf("PROFILE_NOT_FOUND")).isEqualTo(Message.PROFILE_NOT_FOUND);
    }

    @Test
    void toBusinessException_formatsMessage() {
        BusinessException ex = Message.ADDRESS_LIMIT_EXCEEDED.toBusinessException("user-1");
        assertThat(ex.getMessage()).contains("user-1");
        assertThat(Message.ADDRESS_LIMIT_EXCEEDED.getCode()).isEqualTo("UD002");
    }

    @Test
    void toEntityNotFound_formatsMessage() {
        EntityNotFoundException ex = Message.CUSTOMER_NOT_FOUND.toEntityNotFound("u1");
        assertThat(ex.getMessage()).contains("u1");
        assertThat(Message.CUSTOMER_NOT_FOUND.getDetail()).contains("Customer");
    }

    @Test
    void allMessagesHaveCodeAndDetail() {
        for (Message m : Message.values()) {
            assertThat(m.getCode()).isNotBlank();
            assertThat(m.getDetail()).isNotBlank();
        }
    }
}
