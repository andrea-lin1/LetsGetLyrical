package edu.usc.csci310.project.requests;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PrivacyUpdateRequestTest {

    @Test
    public void testGetterAndSetterWhenPrivate() {
        // Arrange
        PrivacyUpdateRequest request = new PrivacyUpdateRequest();

        // Act
        request.setFavorites_is_private(true);
        boolean result = request.isFavorites_is_private();

        // Assert
        assertTrue(result, "Favorites should be private when set to true");
    }

    @Test
    public void testGetterAndSetterWhenPublic() {
        // Arrange
        PrivacyUpdateRequest request = new PrivacyUpdateRequest();

        // Act
        request.setFavorites_is_private(false);
        boolean result = request.isFavorites_is_private();

        // Assert
        assertFalse(result, "Favorites should be public when set to false");
    }

    @Test
    public void testDefaultValue() {
        // Arrange
        PrivacyUpdateRequest request = new PrivacyUpdateRequest();

        // Act
        boolean result = request.isFavorites_is_private();

        // Assert
        assertFalse(result, "Favorites should be public by default");
    }
}