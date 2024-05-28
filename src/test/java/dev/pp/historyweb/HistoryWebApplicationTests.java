package dev.pp.historyweb;

import dev.pp.historyweb.api.image.ImageRepository;
import dev.pp.historyweb.api.location.LocationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest
@EnableAutoConfiguration(exclude = {
		DataSourceAutoConfiguration.class,
		HibernateJpaAutoConfiguration.class
})
class HistoryWebApplicationTests {

	@MockBean
	private ImageRepository imageRepository;

	@MockBean
	private LocationRepository locationRepository;

	@Test
	void contextLoads() {
	}

}
