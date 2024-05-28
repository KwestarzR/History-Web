package dev.pp.historyweb.api.location;

import java.util.List;

public interface LocationService {
    Location save(Location location);

    List<LocationMarkerDto> getAllMarkerLocations();
}
