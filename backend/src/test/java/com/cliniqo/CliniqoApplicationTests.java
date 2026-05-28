package com.cliniqo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@SpringBootTest(classes = CliniqoApplication.class)
class CliniqoApplicationTests {
    @Test
    void contextLoads() {
    }
}
