package com.bookworm.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class BookwormApplicationTests {

    @Test
    void contextLoads() {
        // Verifies the full Spring context starts without errors
    }
}
