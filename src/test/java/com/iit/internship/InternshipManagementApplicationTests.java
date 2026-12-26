package com.iit.internship;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = InternshipManagementApplication.class)
@ActiveProfiles("test")
class InternshipManagementApplicationTests {

    @Test
    void contextLoads() {
    }
}

