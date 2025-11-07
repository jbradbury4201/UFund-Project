package com.ufund.api.ufundapi;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

public class WebConfigTest {

    private WebConfig webConfig;
    private CorsRegistry corsRegistry;

    @BeforeEach
    void setUp() {
        webConfig = new WebConfig();
        corsRegistry = mock(CorsRegistry.class);
    }

    @Test
    void testAddCorsMappings() {
        // Mock the CorsRegistration returned by addMapping
        org.springframework.web.servlet.config.annotation.CorsRegistration corsRegistration = 
            mock(org.springframework.web.servlet.config.annotation.CorsRegistration.class);
        
        when(corsRegistry.addMapping("/**")).thenReturn(corsRegistration);
        when(corsRegistration.allowedMethods("HEAD", "GET", "PUT", "POST", "DELETE", "PATCH"))
            .thenReturn(corsRegistration);

        // Call the method under test
        webConfig.addCorsMappings(corsRegistry);

        // Verify the interactions
        verify(corsRegistry, times(1)).addMapping("/**");
        verify(corsRegistration, times(1)).allowedMethods("HEAD", "GET", "PUT", "POST", "DELETE", "PATCH");
    }

    @Test
    void testWebConfigInstantiation() {
        // Test that WebConfig can be instantiated
        WebConfig config = new WebConfig();
        assertNotNull(config);
    }
}