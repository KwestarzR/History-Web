package dev.pp.historyweb.api.location;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith({MockitoExtension.class, SpringExtension.class})
@WebMvcTest(LocationController.class)
public class LocationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LocationService locationService;

    @Autowired
    private ObjectMapper objectMapper;

    final String idUrl = "test-location";
    final Location location = new Location();

    @BeforeEach
    void setUp() {
        location.setIdUrl(idUrl);
        location.setTitle("Test Location");
        location.setLatitude(1.0);
        location.setLongitude(2.0);
    }

    @Test
    void testSaveLocation_Success() throws Exception {
        String locationJson = objectMapper.writeValueAsString(location);

        when(locationService.existsByUrl("test-location")).thenReturn(false);
        when(locationService.save(any(Location.class))).thenReturn(location);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/locations/save")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(locationJson))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().string("Location saved successfully"));

        verify(locationService, times(1)).existsByUrl("test-location");
        verify(locationService, times(1)).save(any(Location.class));
    }

    @Test
    void testSaveLocation_Conflict() throws Exception {
        String locationJson = objectMapper.writeValueAsString(location);

        when(locationService.existsByUrl(idUrl)).thenReturn(true);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/locations/save")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(locationJson))
                .andExpect(MockMvcResultMatchers.status().isConflict())
                .andExpect(MockMvcResultMatchers.content().string("URL already exists"));

        verify(locationService, times(1)).existsByUrl(idUrl);
        verify(locationService, never()).save(any(Location.class));
    }


}
