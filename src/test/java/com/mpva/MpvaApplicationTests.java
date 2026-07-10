package com.mpva;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class MpvaApplicationTests {

    @Test
    void contextLoads() {
        // Basic integration sanity check to verify application context boot
    }
}
