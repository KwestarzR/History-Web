package dev.pp.historyweb.api.location;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class LocationRepositoryTest {

    @Autowired
    private LocationRepository locationRepository;

    @Test
    public void testFindByIdUrl() {

        Location location = new Location();
        location.setIdUrl("1");
        location.setTitle("Test Location");
        location.setLatitude(123.456);
        location.setLongitude(789.012);
        locationRepository.save(location);

        Location foundLocation = locationRepository.findByIdUrl("1");

        assert foundLocation != null;

    }
}
