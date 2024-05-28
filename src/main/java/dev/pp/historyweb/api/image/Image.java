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

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ImageType type;

    @Transient
    MediaType mediaType;

    public Image() {}


    public Image(String name, MediaType mediaType) {
        this.name = name;
        this.mediaType = mediaType;
        this.type = ImageType.fromMediaType(mediaType);
    }



    @PostLoad
    private void postLoad() {
        if (this.mediaType == null) {
            this.mediaType = determineMediaType(this.type);
        }
    }


    private MediaType determineMediaType(ImageType imageType) {
        switch (imageType) {
            case JPEG -> { return MediaType.IMAGE_JPEG; }
            case PNG -> { return MediaType.IMAGE_PNG; }
            default -> throw new IllegalArgumentException("Unsupported image type: " + type);
        }
    }
}
