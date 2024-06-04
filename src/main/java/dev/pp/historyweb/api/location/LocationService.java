package dev.pp.historyweb.api.location;

import java.util.List;

public interface LocationService {

    boolean existsByUrl(String url);
    Location save(Location location);

    List<LocationMarkerDto> getAllMarkerLocations();
}
