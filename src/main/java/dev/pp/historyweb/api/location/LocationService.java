package dev.pp.historyweb.api.location;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LocationService {

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private ModelMapper modelMapper;

    public LocationService(LocationRepository locationRepository, ModelMapper modelMapper) {
        this.locationRepository = locationRepository;
        this.modelMapper = modelMapper;
    }

    public Location save(Location location) {
        return locationRepository.save(location);
    }

    public List<LocationMarkerDto> getAllMarkerLocations() {
        return locationRepository.findAll().stream()
                .map(location -> modelMapper.map(location, LocationMarkerDto.class))
                .collect(Collectors.toList());
    }


}
