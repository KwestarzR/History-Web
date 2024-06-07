package dev.pp.historyweb.api.location;

import dev.pp.historyweb.api.location.dto.LocationMarkerDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<?> save(@RequestBody Location location) {
        if (locationService.existsByUrl(location.getIdUrl())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("URL already exists");
        }
        locationService.save(location);
        return ResponseEntity.ok("Location saved successfully");
    }

}
