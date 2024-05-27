package dev.pp.historyweb.api.image;

public enum ImageTypeEnum {
    JPEG,
    PNG;

    public static ImageTypeEnum fromString(String imageType) {
        if (imageType == null) {
            throw new IllegalArgumentException("Image type cannot be null");
        }
        return switch (imageType.toUpperCase()) {
            case "JPEG", "JPG" -> JPEG;
            case "PNG" -> PNG;
            default -> throw new IllegalArgumentException("Unsupported image type: " + imageType);
        };
    }
}
