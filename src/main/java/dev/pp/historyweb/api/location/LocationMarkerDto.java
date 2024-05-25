package dev.pp.historyweb.api.location;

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

    public LocationMarkerDto() {}

    public LocationMarkerDto(String idUrl, String title, double latitude,
                             double longitude, String shortDescription) {
        this.idUrl = idUrl;
        this.title = title;
        this.latitude = latitude;
        this.longitude = longitude;
        this.shortDescription = shortDescription;
    }
}
