package dev.pp.historyweb.api.image;

import org.springframework.http.MediaType;

public enum ImageType {
    JPEG,
    PNG;

    public static ImageType fromString(String imageType) {
        if (imageType == null) {
            throw new IllegalArgumentException("Image type cannot be null");
        }
        return switch (imageType.toUpperCase()) {
            case "JPEG", "JPG" -> JPEG;
            case "PNG" -> PNG;
            default -> throw new IllegalArgumentException("Unsupported image type: " + imageType);
        };
    }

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
