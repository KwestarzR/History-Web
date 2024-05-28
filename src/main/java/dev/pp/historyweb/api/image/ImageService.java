package dev.pp.historyweb.api.image;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ImageService {

    ResponseEntity<Resource> loadProfileImage(Long imageId);
    Image saveImage(MultipartFile file) throws IOException;
}
