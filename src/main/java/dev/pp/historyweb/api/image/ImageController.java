package dev.pp.historyweb.api.image;

import dev.pp.historyweb.api.location.Location;
import dev.pp.historyweb.api.location.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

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
    public ResponseEntity<Resource> getImage(@PathVariable String idUrl) {
        try {
            Location location = locationRepository.findByIdUrl(idUrl);
            if (location == null || location.getProfileImage() == null) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = imageService.loadImage(location.getProfileImage());
            if (resource == null || !resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            MediaType mediaType = MediaType.IMAGE_JPEG;
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(mediaType);

            return ResponseEntity.ok().headers(headers).body(resource);

        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }

}
