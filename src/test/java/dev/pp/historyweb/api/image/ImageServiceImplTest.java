package dev.pp.historyweb.api.image;



import org.apache.commons.lang3.reflect.FieldUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ImageServiceImplTest {

    @Mock
    private ImageRepository imageRepository;

    @InjectMocks
    private ImageServiceImpl imageServiceImpl;

    @TempDir
    Path tempDir;

    private final Long imageId = 1L;
    private Image image = new Image();
    private final String validImageName = "testImage.jpg";
    String imagesLocation;

    @BeforeEach
    void setUp() throws IOException {
        imageServiceImpl = new ImageServiceImpl(imageRepository);
        imagesLocation = new ClassPathResource((validImageName)).getFile().getParent();
        image.setId(imageId);
        image.setType(ImageType.JPEG);
        image.setMediaType(MediaType.IMAGE_JPEG);
    }

    @Test
    void testGetallImageIds() {
        Image image2 = new Image();
        image2.setId(2L);

        when(imageRepository.findAll()).thenReturn(Arrays.asList(image, image2));
        ResponseEntity<List<Long>> response = imageServiceImpl.getAllImageIds();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());
        assertEquals(Arrays.asList(1L, 2L), response.getBody());
    }


    @Test
    void testLoadImage_Success() throws Exception {
        image.setName(validImageName);
        FieldUtils.writeField(imageServiceImpl, "imagesLocation", imagesLocation, true);

        imageServiceImpl = spy(imageServiceImpl);
        Method loadImageMethod = ImageServiceImpl.class.getDeclaredMethod("loadImage",
                String.class);
        loadImageMethod.setAccessible(true);

        Resource resource = (Resource) loadImageMethod.invoke(imageServiceImpl, image.getName());

        assertNotNull(resource);
        assertTrue(resource.exists());
    }

    @Test
    void testLoadImage_NotFound() throws Exception {
        image.setName("notExistentImage.jpg");
        FieldUtils.writeField(imageServiceImpl, "imagesLocation", imagesLocation, true);

        imageServiceImpl = spy(imageServiceImpl);
        Method loadImageMethod = ImageServiceImpl.class.getDeclaredMethod("loadImage",
                String.class);
        loadImageMethod.setAccessible(true);

        Throwable exception = assertThrows(InvocationTargetException.class,
                () -> loadImageMethod.invoke(imageServiceImpl, image.getName()));

        assertInstanceOf(FileNotFoundException.class, exception.getCause(), "Expected FileNotFoundException but got " + exception.getCause().getClass());

    }

    @Test
    void testLoadImage_AsResponse_Success() throws IllegalAccessException {
        image.setName(validImageName);
        FieldUtils.writeField(imageServiceImpl, "imagesLocation", imagesLocation, true);

        when(imageRepository.findById(imageId)).thenReturn(Optional.of(image));

        ResponseEntity<Resource> response = imageServiceImpl.loadImageAsResponse(imageId);

        assertEquals(MediaType.IMAGE_JPEG, response.getHeaders().getContentType());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().exists());
    }

    @Test
    void testLoadImage_AsResponse_NotFound() throws IllegalAccessException {
        image.setName("notExistentImage.jpg");
        FieldUtils.writeField(imageServiceImpl, "imagesLocation", imagesLocation, true);

        when(imageRepository.findById(imageId)).thenReturn(Optional.of(image));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class ,
                () -> imageServiceImpl.loadImageAsResponse(imageId));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exception.getStatusCode());

    }

    @Test
    void testSaveImage_Success() throws IOException, IllegalAccessException {
        image.setName(validImageName);
        FieldUtils.writeField(imageServiceImpl, "imagesLocation", tempDir.toString(), true);

        byte[] content = Files.readAllBytes(Paths.get(imagesLocation + "/" + validImageName));
        MockMultipartFile mockMultipartFile = new MockMultipartFile(
                "file", validImageName, image.getMediaType().toString(), content);

        when(imageRepository.save(any(Image.class))).thenAnswer(invocation -> {
            Image savedImage = invocation.getArgument(0);
            savedImage.setId(imageId);
            return savedImage;
        });
        Image savedImage = imageServiceImpl.saveImage(mockMultipartFile);

        assertNotNull(savedImage);
        assertEquals(validImageName, savedImage.getName());
        assertEquals(image.getMediaType().toString(), savedImage.getMediaType().toString());
        verify(imageRepository, times(1)).save(any(Image.class));
    }

    @Test
    void testSaveImage_InvalidFileName() throws IllegalAccessException {
        image.setName(validImageName);
        FieldUtils.writeField(imageServiceImpl, "imagesLocation", imagesLocation, true);


        MockMultipartFile mockMultipartFile = new MockMultipartFile(
                "file", "invalidFileName..jpg", image.getMediaType().toString(), new byte[0]);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> imageServiceImpl.saveImage(mockMultipartFile));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Invalid image file name: invalidFileName..jpg", exception.getReason());
    }

    @Test
    void testSaveImage_FileAlreadyExists() throws IOException, NoSuchFieldException, IllegalAccessException {

        when(imageRepository.save(any(Image.class))).thenAnswer(invocation -> {
            Image savedImage = invocation.getArgument(0);
            savedImage.setId(imageId);
            return savedImage;
        });

        Field field = ImageServiceImpl.class.getDeclaredField("imagesLocation");
        field.setAccessible(true);
        field.set(imageServiceImpl, imagesLocation);

        byte[] content = "Test content".getBytes();
        MockMultipartFile mockMultipartFile = new MockMultipartFile(
                "file", validImageName, MediaType.IMAGE_JPEG_VALUE, content);

        Image savedImage = imageServiceImpl.saveImage(mockMultipartFile);

        assertNotNull(savedImage);
        assertNotEquals(validImageName, savedImage.getName());
        verify(imageRepository, times(1)).save(any(Image.class));
    }


}
