package dev.pp.historyweb.api.location.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LocationSubpageDto {
    private String idUrl;
    private String title;
    private double latitude;
    private double longitude;
    private String fullDescription;
    private Long profileImageId;
    private String imageGallery;
}
