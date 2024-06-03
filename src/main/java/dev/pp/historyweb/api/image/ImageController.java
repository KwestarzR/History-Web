package dev.pp.historyweb.api.image;

import dev.pp.historyweb.api.location.Location;
import dev.pp.historyweb.api.location.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;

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

    @GetMapping("/ids")
    public ResponseEntity<List<Long>> getAllImageIds() {
        return imageService.getAllImageIds();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> getImage(@PathVariable Long id) {
        return imageService.loadImageAsResponse(id);
    }

    @GetMapping("/profile/{idUrl}")
    public ResponseEntity<Resource> getProfileImage(@PathVariable String idUrl) {
        Location location = locationRepository.findByIdUrl(idUrl);
        if (location == null || location.getProfileImageId() == null) {
            return ResponseEntity.notFound().build();
        }
        return imageService.loadImageAsResponse(location.getProfileImageId());
    }

    @PostMapping("/upload")
    public ResponseEntity<Image> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            Image image = imageService.saveImage(file);
            return ResponseEntity.ok(image);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error uploading image", e);
        }
    }

}
