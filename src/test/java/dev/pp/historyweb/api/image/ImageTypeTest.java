package dev.pp.historyweb.api.image;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.junit.jupiter.api.Assertions.*;

public class ImageTypeTest {

    @Test
    void testValidJpeg() {
        assertEquals(ImageType.JPEG, ImageType.fromMediaType(MediaType.IMAGE_JPEG));
    }

    @Test
    void testValidPng() {
        assertEquals(ImageType.PNG, ImageType.fromMediaType(MediaType.IMAGE_PNG));
    }

    @Test
    void testInvalidType() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> ImageType.fromMediaType(MediaType.IMAGE_GIF));

        String expectedMessage = "Unsupported image type: image/gif";
        String actualMessage = exception.getMessage();

        assertTrue(actualMessage.contains(expectedMessage));
    }

    @Test
    void testNullType() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> ImageType.fromMediaType(null));

        String expectedMessage = "Media type cannot be null";
        String actualMessage = exception.getMessage();

        assertTrue(actualMessage.contains(expectedMessage));
    }
}
