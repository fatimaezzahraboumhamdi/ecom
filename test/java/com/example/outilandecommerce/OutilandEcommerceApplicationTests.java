package com.example.outilandecommerce;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.properties")
class OutilandEcommerceApplicationTests {

    @Test
    void contextLoads() {
        // Test simple - vérification que le contexte Spring Boot se charge
    }
}