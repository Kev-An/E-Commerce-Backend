package com.resumecommerce.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.resumecommerce.dto.AuthDtos.RegisterRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class AuthServiceTest {
    @Autowired
    private AuthService authService;

    @Test
    void registersCustomerAndReturnsJwt() {
        var response = authService.register(new RegisterRequest("Kevin User", "kevin@example.com", "Password@123"));

        assertThat(response.token()).isNotBlank();
        assertThat(response.user().email()).isEqualTo("kevin@example.com");
        assertThat(response.user().role().name()).isEqualTo("CUSTOMER");
    }
}
