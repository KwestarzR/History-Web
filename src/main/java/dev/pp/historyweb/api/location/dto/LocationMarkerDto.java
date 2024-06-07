package dev.pp.historyweb.api.location.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LocationMarkerDto {
    private String idUrl;
    private String title;
    private double latitude;
    private double longitude;
    private String shortDescription;

}
