package dev.pp.historyweb.api.image;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

public interface ImageService {

    ResponseEntity<Resource> loadProfileImage(Long imageId);
}
