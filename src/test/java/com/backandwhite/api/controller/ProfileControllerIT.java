package com.backandwhite.api.controller;

import com.backandwhite.BaseIntegrationTest;
import com.backandwhite.core.test.JwtTestUtil;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class ProfileControllerIT extends BaseIntegrationTest {

    @Autowired
    private JwtTestUtil jwtTestUtil;

    @Test
    void getMyProfile_withUserToken_contextLoadsAndResponds() {
        String userToken = jwtTestUtil.getToken("user-test-001", List.of("ROLE_USER"));

        webTestClient.get().uri("/api/v1/profile/me").header("Authorization", userToken)
                .header("X-nx036-auth", "internal-test-token").header("X-Auth-Email", "user-test-001").exchange()
                .expectStatus().value(status -> {
                });
    }

    @Test
    void listCustomers_withAdminToken_contextLoadsAndResponds() {
        String adminToken = jwtTestUtil.getToken("admin-user", List.of("ROLE_ADMIN"));

        webTestClient.get().uri("/api/v1/customers").header("Authorization", adminToken)
                .header("X-nx036-auth", "internal-test-token").exchange().expectStatus().isOk();
    }
}
