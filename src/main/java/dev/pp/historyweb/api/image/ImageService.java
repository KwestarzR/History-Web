package dev.pp.historyweb.api.image;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ImageService {

    ResponseEntity<List<Long>> getAllImageIds();
    ResponseEntity<Resource> loadImageAsResponse(Long imageId);
    Image saveImage(MultipartFile file) throws IOException;
}
