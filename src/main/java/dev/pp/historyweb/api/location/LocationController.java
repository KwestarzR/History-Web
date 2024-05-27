package dev.pp.historyweb.api.location;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/locations")
public class LocationController {

    private final LocationService locationService;

    @Autowired
    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }


    @GetMapping()
    public List<LocationMarkerDto> getMarkerLocations() {
        return locationService.getAllMarkerLocations();
    }

    @PostMapping("/save")
    public Location save(@RequestBody Location location) {
        return locationService.save(location);
    }

}
