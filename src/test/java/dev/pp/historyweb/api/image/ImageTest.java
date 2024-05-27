package dev.pp.historyweb.api.image;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.junit.jupiter.api.Assertions.*;

public class ImageTest {

    @Test
    public void testDetermineMediaTypeWithJpeg() {
        Image image = new Image("testImage", "JPEG");
        assertEquals(MediaType.IMAGE_JPEG, image.getMediaType());
    }

    @Test
    public void testDetermineMediaTypeWithJpg() {
        Image image = new Image("testImage", "JPG");
        assertEquals(MediaType.IMAGE_JPEG, image.getMediaType());
    }

    @Test
    public void testDetermineMediaTypeWithPng() {
        Image image = new Image("testImage", "PNG");
        assertEquals(MediaType.IMAGE_PNG, image.getMediaType());
    }

    @Test
    public void testDetermineMediaTypeWithInvalidTye() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> new Image("testImage", "GIF"));
        String expectedMessage = "Unsupported image type: GIF";
        String actualMessage = exception.getMessage();

        assertTrue(actualMessage.contains(expectedMessage));
    }
}
