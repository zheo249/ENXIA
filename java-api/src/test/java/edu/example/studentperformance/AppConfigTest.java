package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AppConfigTest {

    @Test
    void appConfigInstanceIsNotNull() {
        // Arrange

        // Act
        AppConfig config = AppConfig.getInstance();

        // Assert
        assertNotNull(config);
    }

    @Test
    void appConfigReturnsSameInstance() {
        // Arrange

        // Act
        AppConfig config1 = AppConfig.getInstance();
        AppConfig config2 = AppConfig.getInstance();

        // Assert
        assertSame(config1, config2);
    }
}
