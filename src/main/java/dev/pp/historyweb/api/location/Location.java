package dev.pp.historyweb.api.location;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity(name = "location")
@Table(name = "locations")
public class Location {

    @Id
    @Column(name = "id_url", unique = true, nullable = false)
    private String idUrl;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    private String shortDescription;
    private String fullDescription;
    private Long profileImageId;
    private String imageGallery;

}
