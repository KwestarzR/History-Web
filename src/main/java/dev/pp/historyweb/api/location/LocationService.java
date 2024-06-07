package dev.pp.historyweb.api.location;

import dev.pp.historyweb.api.location.dto.LocationMarkerDto;
import dev.pp.historyweb.api.location.dto.LocationSubpageDto;

import java.util.List;

public interface LocationService {

    boolean existsByUrl(String url);
    Location save(Location location);

    List<LocationMarkerDto> getAllMarkerLocations();
    LocationSubpageDto getLocationInfo(String idUrl);
}
