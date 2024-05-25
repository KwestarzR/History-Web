package dev.pp.historyweb.api.location;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/locations")
public class LocationController {

    @Autowired
    private LocationService locationService;


    @GetMapping()
    public List<LocationMarkerDto> getMarkerLocations() {
        return locationService.getAllMarkerLocations();
    }

    @PostMapping("/save")
    public Location save(@RequestBody Location location) {
        return locationService.save(location);
    }

}
