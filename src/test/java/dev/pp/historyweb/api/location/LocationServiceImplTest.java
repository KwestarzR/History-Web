package dev.pp.historyweb.api.location;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LocationServiceImplTest {

    @Mock
    private LocationRepository locationRepository;

    @InjectMocks
    private LocationServiceImpl locationServiceImpl;

    private Location location;

    @BeforeEach
    void setUp() {
        location = new Location();
        location.setIdUrl("test-location");
        location.setTitle("Test Location");
        location.setLatitude(1.0);
        location.setLongitude(2.0);
    }

    @Test
    void saveTest() {
        when(locationRepository.save(location)).thenReturn(location);
        Location savedLocation = locationServiceImpl.save(location);
        verify(locationRepository, times(1)).save(any(Location.class));
        assertNotNull(savedLocation);
        assertEquals("test-location", savedLocation.getIdUrl());
        assertEquals("Test Location", savedLocation.getTitle());
        assertEquals(1.0, savedLocation.getLatitude(), 0.001);
        assertEquals(2.0, savedLocation.getLongitude(), 0.001);
    }

    @Test
    void testExistsByUrl_WhenExists() {
        String existingUrl = "existing-url";

        // Mock behavior of locationRepository.existsByIdUrl
        when(locationRepository.existsByIdUrl(existingUrl)).thenReturn(true);

        // Call the service method
        boolean exists = locationServiceImpl.existsByUrl(existingUrl);

        // Verify the result
        assertTrue(exists);

        // Verify that locationRepository.existsByIdUrl was called once with correct argument
        verify(locationRepository, times(1)).existsByIdUrl(existingUrl);
    }

    @Test
    void testExistsByUrl_WhenNotExists() {
        String nonExistingUrl = "non-existing-url";

        // Mock behavior of locationRepository.existsByIdUrl
        when(locationRepository.existsByIdUrl(nonExistingUrl)).thenReturn(false);

        // Call the service method
        boolean exists = locationServiceImpl.existsByUrl(nonExistingUrl);

        // Verify the result
        assertFalse(exists);

        // Verify that locationRepository.existsByIdUrl was called once with correct argument
        verify(locationRepository, times(1)).existsByIdUrl(nonExistingUrl);
    }
}
