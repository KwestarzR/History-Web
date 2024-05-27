package dev.pp.historyweb.api.image;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.http.MediaType;

@Data
@Entity(name = "image")
@Table(name = "images")
public class Image {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String type;

    @Transient
    MediaType mediaType;

    public Image() {}

    public Image(String name, String type) {
        this.name = name;
        this.type = type;
        this.mediaType = determineMediaType(type);
    }

    @PostLoad
    private void postLoad() {
        this.mediaType = determineMediaType(this.type);
    }

    private MediaType determineMediaType(String type) {
        ImageTypeEnum imageType = ImageTypeEnum.fromString(type);
        switch (imageType) {
            case JPEG -> { return MediaType.IMAGE_JPEG; }
            case PNG -> { return MediaType.IMAGE_PNG; }
            default -> throw new IllegalArgumentException("Unsupported image type: " + type);
        }
    }
}
