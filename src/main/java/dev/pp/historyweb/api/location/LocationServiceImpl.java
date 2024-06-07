package dev.pp.historyweb.api.location;

import dev.pp.historyweb.api.location.dto.LocationMarkerDto;
import dev.pp.historyweb.api.location.dto.LocationSubpageDto;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LocationServiceImpl implements LocationService {

    private final LocationRepository locationRepository;

    private final ModelMapper modelMapper;

    @Autowired
    public LocationServiceImpl(LocationRepository locationRepository, ModelMapper modelMapper) {
        this.locationRepository = locationRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public boolean existsByUrl(String url) {
        return locationRepository.existsByIdUrl(url);
    }

    public Location save(Location location) {
        return locationRepository.save(location);
    }

    @Override
    public List<LocationMarkerDto> getAllMarkerLocations() {
        return locationRepository.findAll().stream()
                .map(location -> modelMapper.map(location, LocationMarkerDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public LocationSubpageDto getLocationInfo(String idUrl) {
        return modelMapper.map(locationRepository.findByIdUrl(idUrl), LocationSubpageDto.class);
    }

}
