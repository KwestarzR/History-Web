package dev.pp.historyweb.api.location;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;


public class LocationRepositoryTest {

    @Mock
    private LocationRepository locationRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void findByIdUrl() {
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

}
