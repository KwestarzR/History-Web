package dev.pp.historyweb.api.image;

import dev.pp.historyweb.api.location.Location;
import dev.pp.historyweb.api.location.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/images")
public class ImageController {

    private final ImageService imageService;
    private final LocationRepository locationRepository;

    @Autowired
    public ImageController(ImageService imageService, LocationRepository locationRepository) {
        this.imageService = imageService;
        this.locationRepository = locationRepository;
    }

    @GetMapping("/profile/{idUrl}")
    public ResponseEntity<Resource> getProfileImage(@PathVariable String idUrl) {
        Location location = locationRepository.findByIdUrl(idUrl);
        if (location == null || location.getProfileImageId() == null) {
            return ResponseEntity.notFound().build();
        }
        return imageService.loadProfileImage(location.getProfileImageId());
    }

}
