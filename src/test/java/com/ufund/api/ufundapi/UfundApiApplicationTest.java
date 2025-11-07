package com.ufund.api.ufundapi;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class UfundApiApplicationTest {

    @Test
    void testMain() {
        assertDoesNotThrow(() -> {
            assertNotNull(UfundApiApplication.class);
            assertNotNull(UfundApiApplication.class.getMethod("main", String[].class));
        });
    }

    @Test
    void testApplicationContextLoads() {
        assertTrue(true);
    }

    @Test
    void testClassStructure() {
        Class<?> appClass = UfundApiApplication.class;
        assertNotNull(appClass);
        assertTrue(appClass.isAnnotationPresent(org.springframework.boot.autoconfigure.SpringBootApplication.class));
        try {
            appClass.getMethod("main", String[].class);
        } catch (NoSuchMethodException e) {
            fail("Main method should exist");
        }
    }
}