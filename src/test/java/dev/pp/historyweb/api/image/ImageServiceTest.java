package dev.pp.historyweb.api.image;



import org.apache.commons.lang3.reflect.FieldUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ImageServiceTest {

    @Mock
    private ImageRepository imageRepository;

    @InjectMocks
    private ImageService imageService;

    private Long imageId = 1L;
    private Image image = new Image();
    private String validImageName = "testImage.jpg";
    private String imagesLocation;

    @BeforeEach
    void setUp() throws IllegalAccessException, IOException {
        imageService = new ImageService(imageRepository);
        imagesLocation = getClasspathResource(validImageName).getFile().getParent();
        FieldUtils.writeField(imageService, "imagesLocation", imagesLocation, true);
        image = new Image();
        image.setId(imageId);
        image.setType("JPG");
        image.setMediaType(MediaType.IMAGE_JPEG);
    }

    @Test
    void testLoadImage_Success() throws Exception {
        image.setName(validImageName);
        imageService = spy(imageService);
        Method loadImageMethod = ImageService.class.getDeclaredMethod("loadImage",
                String.class);
        loadImageMethod.setAccessible(true);

        Resource resource = (Resource) loadImageMethod.invoke(imageService, image.getName());

        assertNotNull(resource);
        assertTrue(resource.exists());
    }

    @Test
    void testLoadImage_NotFound() throws Exception {
        image.setName("notExistentImage.jpg");
        imageService = spy(imageService);
        Method loadImageMethod = ImageService.class.getDeclaredMethod("loadImage",
                String.class);
        loadImageMethod.setAccessible(true);

        Throwable exception = assertThrows(InvocationTargetException.class,
                () -> loadImageMethod.invoke(imageService, image.getName()));

        assertInstanceOf(FileNotFoundException.class, exception.getCause(), "Expected FileNotFoundException but got " + exception.getCause().getClass());

    }

    @Test
    void testLoadProfileImage_Success() {
        image.setName(validImageName);

        when(imageRepository.findById(imageId)).thenReturn(Optional.of(image));

        ResponseEntity<Resource> response = imageService.loadProfileImage(imageId);

        assertEquals(MediaType.IMAGE_JPEG, response.getHeaders().getContentType());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().exists());
    }

    @Test
    void testLoadProfileImage_NotFound() {
        image.setName("notExistentImage.jpg");

        when(imageRepository.findById(imageId)).thenReturn(Optional.of(image));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class ,
                () -> imageService.loadProfileImage(imageId));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exception.getStatusCode());

    }

    private Resource getClasspathResource(String fileName) {
        return new ClassPathResource(fileName);
    }

}
