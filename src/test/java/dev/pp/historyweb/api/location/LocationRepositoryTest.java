package dev.pp.historyweb.api.location;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;


public class LocationRepositoryTest {

    @Mock
    private LocationRepository locationRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void findByIdUrl() {
        String idUrl = "1";
        Location location = new Location();
        location.setIdUrl(idUrl);
        location.setTitle("Test Location");

        when(locationRepository.findByIdUrl(idUrl)).thenReturn(location);
        Optional<Location> foundLocationOptional = Optional.ofNullable(locationRepository.findByIdUrl(idUrl));

        assertTrue(foundLocationOptional.isPresent());
        Location foundLocation = foundLocationOptional.get();
        assertEquals(location.getIdUrl(), foundLocation.getIdUrl());
        assertEquals(location.getTitle(), foundLocation.getTitle());
    }

    @Test
    void testExistsByIdUrl_WhenExists() {
        String existingIdUrl = "existing-id-url";

        when(locationRepository.existsByIdUrl(existingIdUrl)).thenReturn(true);

        boolean exists = locationRepository.existsByIdUrl(existingIdUrl);

        assertTrue(exists);
    }

    @Test
    void testExistsByIdUrl_WhenNotExists() {
        String nonExistingIdUrl = "non-existing-id-url";

        when(locationRepository.existsByIdUrl(nonExistingIdUrl)).thenReturn(false);

        boolean exists = locationRepository.existsByIdUrl(nonExistingIdUrl);
        assertFalse(exists);
    }

}
