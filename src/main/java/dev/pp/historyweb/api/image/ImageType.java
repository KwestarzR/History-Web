package dev.pp.historyweb.api.image;

import org.springframework.http.MediaType;

public enum ImageType {
    JPEG,
    PNG;

    public static ImageType fromMediaType(MediaType mediaType) {
        if (mediaType == null) {
            throw new IllegalArgumentException("Media type cannot be null");
        }
        return switch (mediaType.toString()) {
            case MediaType.IMAGE_JPEG_VALUE -> JPEG;
            case MediaType.IMAGE_PNG_VALUE -> PNG;
            default -> throw new IllegalArgumentException("Unsupported image type: " + mediaType);
        };
    }
}
