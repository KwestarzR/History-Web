package dev.pp.historyweb.api.image;

import dev.pp.historyweb.api.location.Location;
import dev.pp.historyweb.api.location.LocationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ImageControllerTest {

    @Mock
    private ImageService imageService;

    @Mock
    private LocationRepository locationRepository;

    private ImageController imageController;
    private String idUrl = "test-id-url";
    private Location location = new Location();
    private String validImageName = "testImage.jpg";

    @BeforeEach
    void setUp() {
        imageController = new ImageController(imageService, locationRepository);
    }

    @Test
    void testGetProfileImage_Success() {
        long profileImageId = 1L;
        location.setProfileImageId(profileImageId);

        when(locationRepository.findByIdUrl(idUrl)).thenReturn(location);

        Resource resource = new ClassPathResource(validImageName);
        when(imageService.loadProfileImage(profileImageId)).thenReturn(ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(resource));

        ResponseEntity<Resource> response = imageController.getProfileImage(idUrl);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(MediaType.IMAGE_JPEG, response.getHeaders().getContentType());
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

}
