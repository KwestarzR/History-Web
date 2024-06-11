package dev.pp.historyweb.api.image;

import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;

@Service
public class ImageServiceImpl implements ImageService {

    @Value("${images.location}")
    private String imagesLocation;

    private final ImageRepository imageRepository;

    @Autowired
    public ImageServiceImpl(ImageRepository imageRepository) {
        this.imageRepository = imageRepository;
    }

    @Override
    public ResponseEntity<List<Long>> getAllImageIds() {
        List<Long> imageIds = imageRepository.findAll()
                .stream()
                .map(Image::getId)
                .toList();
        return new ResponseEntity<>(imageIds, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<Resource> loadImageAsResponse(Long imageId) {
        Image image = imageRepository.findById(imageId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found with id: " + imageId));
        try {
            Resource resource = loadImage(image.getName());
            MediaType mediaType = image.getMediaType();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(mediaType);
            return ResponseEntity.ok().headers(headers).body(resource);
        }
        catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error loading image", e);
        }
    }

    private Resource loadImage(String filename) throws IOException {
        if (imagesLocation == null || imagesLocation.isEmpty()) {
            throw new FileNotFoundException("images.location is not configured");
        }
        try {
            Path filePath = Paths.get(imagesLocation).resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if(resource.exists()) {
                return resource;
            } else {
                throw new FileNotFoundException("File not found: " + filename);
            }
        } catch (MalformedURLException e) {
            throw new FileNotFoundException("File not found: " + filename);
        }
    }

    @Override
    public Image saveImage(MultipartFile file) throws IOException {
        String originalFileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
        MediaType mediaType = MediaType.parseMediaType(Objects.requireNonNull(file.getContentType()));

        if (originalFileName.isEmpty() || originalFileName.contains("..")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid image file name: " + originalFileName);
        }

        String fileName = originalFileName;
        Path targetLocation = Paths.get(imagesLocation).resolve(fileName);

        int count = 0;
        while (Files.exists(targetLocation)) {
            String baseName = FilenameUtils.getBaseName(originalFileName);
            String extension = FilenameUtils.getExtension(originalFileName);
            fileName = baseName + "_" + System.currentTimeMillis() + "_" + count + "." + extension;
            targetLocation = Paths.get(imagesLocation).resolve(fileName);
            count++;
        }

        Image image = new Image(fileName, mediaType);
        imageRepository.save(image);
        Files.copy(file.getInputStream(), targetLocation);
        return image;
    }
}
