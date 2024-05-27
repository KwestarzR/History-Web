package dev.pp.historyweb.api.image;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ImageTypeEnumTest {

    @Test
    public void testValidJpeg() {
        assertEquals(ImageTypeEnum.JPEG, ImageTypeEnum.fromString("JPEG"));
        assertEquals(ImageTypeEnum.JPEG, ImageTypeEnum.fromString("JPG"));
        assertEquals(ImageTypeEnum.JPEG, ImageTypeEnum.fromString("jpg"));
        assertEquals(ImageTypeEnum.JPEG, ImageTypeEnum.fromString("jpeg"));
    }

    @Test
    public void testValidPng() {
        assertEquals(ImageTypeEnum.PNG, ImageTypeEnum.fromString("PNG"));
        assertEquals(ImageTypeEnum.PNG, ImageTypeEnum.fromString("png"));
    }

    @Test
    public void testInvalidType() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> ImageTypeEnum.fromString("GIF"));

        String expectedMessage = "Unsupported image type: GIF";
        String actualMessage = exception.getMessage();

        assertTrue(actualMessage.contains(expectedMessage));
    }

    @Test
    public void testNullType() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> ImageTypeEnum.fromString(null));

        String expectedMessage = "Image type cannot be null";
        String actualMessage = exception.getMessage();

        assertTrue(actualMessage.contains(expectedMessage));
    }
}
