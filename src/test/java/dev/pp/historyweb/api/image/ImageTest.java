package dev.pp.historyweb.api.image;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ImageTest {

    @Test
    void testImageConstructorAndPostLoad() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        String name = "test-image.jpg";
        MediaType mediaType = mock(MediaType.class);
        when(mediaType.toString()).thenReturn("image/jpeg");

        Image image = new Image(name, mediaType);

        assertEquals(name, image.getName());
        assertEquals(mediaType, image.getMediaType());
        assertEquals(ImageType.JPEG, image.getType());

        Method postLoad = Image.class.getDeclaredMethod("postLoad");
        postLoad.setAccessible(true);
        postLoad.invoke(image);
        assertEquals(MediaType.IMAGE_JPEG.toString(), image.getMediaType().toString());
    }


}
