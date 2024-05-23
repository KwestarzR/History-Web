package dev.pp.historyweb.api.location;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@WebMvcTest(LocationController.class)
public class LocationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LocationService locationService;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testSaveLocation() throws Exception {
        Location location = new Location();
        location.setIdUrl("test-location");
        location.setTitle("Test Location");
        location.setLatitude(1.0);
        location.setLongitude(2.0);

        String locationJson = objectMapper.writeValueAsString(location);

        when(locationService.save(any(Location.class))).thenReturn(location);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/locations/save")
                .contentType("application/json")
                .content(locationJson))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.idUrl").value("test-location"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Test Location"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.latitude").value(1.0))
                .andExpect(MockMvcResultMatchers.jsonPath("$.longitude").value(2.0));

        verify(locationService, times(1)).save(any(Location.class));
    }


}
