package dev.pp.historyweb.api.image;

import dev.pp.historyweb.api.location.Location;
import dev.pp.historyweb.api.location.LocationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@ExtendWith({MockitoExtension.class, SpringExtension.class})
@WebMvcTest(ImageController.class)
public class ImageControllerTest {

    @MockBean
    private ImageService imageService;

    @MockBean
    private LocationRepository locationRepository;

    @Autowired
    private MockMvc mockMvc;

    private ImageController imageController;
    private final String idUrl = "test-id-url";
    private final Location location = new Location();

    private String imagesLocation;
    private final Long imageId = 1L;
    private final String validImageName = "testImage.jpg";
    private final Image image = new Image();


    @BeforeEach
    void setUp() throws IOException {
        imageController = new ImageController(imageService, locationRepository);
        mockMvc = MockMvcBuilders.standaloneSetup(imageController).build();
        imagesLocation = new ClassPathResource((validImageName)).getFile().getParent();
        image.setId(imageId);
        image.setName(validImageName);
        image.setType(ImageType.JPEG);
        image.setMediaType(MediaType.IMAGE_JPEG);
    }

    @Test
    void testGetAllImageIds() throws Exception {
        List<Long> imageIds = Arrays.asList(imageId, 2L);
        ResponseEntity<List<Long>> response = new ResponseEntity<>(imageIds, HttpStatus.OK);
        when(imageService.getAllImageIds()).thenReturn(response);

        mockMvc.perform(get("/api/images/ids"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value(imageId))
                .andExpect(jsonPath("$[1]").value(2L));
    }



    @Test
    void testGetProfileImage_Success() {
        long profileImageId = 1L;
        location.setProfileImageId(profileImageId);

        when(locationRepository.findByIdUrl(idUrl)).thenReturn(location);

        Resource resource = new ClassPathResource(validImageName);
        when(imageService.loadImageAsResponse(profileImageId)).thenReturn(ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(resource));

        ResponseEntity<Resource> response = imageController.getProfileImage(idUrl);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(MediaType.IMAGE_JPEG, response.getHeaders().getContentType());
        assertNotNull(response.getBody());
    }

    @Test
    void testGetImage_Success() {
        Resource resource = new ClassPathResource(validImageName);
        when(imageService.loadImageAsResponse(imageId)).thenReturn(ResponseEntity.ok()
                .contentType(image.getMediaType())
                .body(resource));

        ResponseEntity<Resource> response = imageController.getImage(imageId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(image.getMediaType(), response.getHeaders().getContentType());
        assertNotNull(response.getBody());
    }

    @Test
    void testGetProfileImage_NotFound() {
        when(locationRepository.findByIdUrl(idUrl)).thenReturn(null);

        ResponseEntity<Resource> response = imageController.getProfileImage(idUrl);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void testUploadImage_Success() throws Exception {
        byte[] content = Files.readAllBytes(Paths.get(imagesLocation + '/' + validImageName));
        MockMultipartFile mockMultipartFile = new MockMultipartFile(
                "file", validImageName, MediaType.IMAGE_JPEG_VALUE, content);

        when(imageService.saveImage(any(MockMultipartFile.class))).thenReturn(image);

        mockMvc.perform(multipart("/api/images/upload")
                .file(mockMultipartFile))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(imageId))
                .andExpect(jsonPath("$.name").value(validImageName))
                .andExpect(jsonPath("$.type").value(image.getType().toString()));
    }

    @Test
    void testUploadImage_InternalServerError() throws Exception {
        MockMultipartFile mockMultipartFile = new MockMultipartFile(
                "file", validImageName, MediaType.IMAGE_JPEG_VALUE, new byte[0]);

        when(imageService.saveImage(any(MockMultipartFile.class)))
                .thenThrow(new IOException("Error uploading image"));

        mockMvc.perform(multipart("/api/images/upload")
                .file(mockMultipartFile))
                .andExpect(status().isInternalServerError())
                .andExpect(status().reason("Error uploading image"));

    }


}
