package dev.pp.historyweb.web;

import dev.pp.historyweb.api.location.LocationService;
import dev.pp.historyweb.api.location.dto.LocationSubpageDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import static org.mockito.BDDMockito.given;

@ExtendWith(SpringExtension.class)
@WebMvcTest(WebController.class)
public class WebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LocationService locationService;

    @Test
    void testGetMap() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/map"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("map"));
    }

    @Test
    void testGetLocationSubpage() throws Exception {
        // Given
        String idUrl = "test-id";
        LocationSubpageDto location = new LocationSubpageDto();
        location.setTitle("Test Location");
        location.setFullDescription("This is a test description.\nWith multiple lines.");
        location.setLatitude(52.4064);
        location.setLongitude(16.9252);

        given(locationService.getLocationInfo(idUrl)).willReturn(location);

        // When & Then
        mockMvc.perform(MockMvcRequestBuilders.get("/locations/{idUrl}", idUrl))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("location"))
                .andExpect(MockMvcResultMatchers.model().attribute("location", location));
    }
}
