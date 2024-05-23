package dev.pp.historyweb;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;

//@EnableAutoConfiguration(exclude = {
//		DataSourceAutoConfiguration.class,
//		HibernateJpaAutoConfiguration.class
//})
@SpringBootTest
@ComponentScan(basePackages = "dev.pp.historyweb.api.location")
class HistoryWebApplicationTests {

	@Test
	void contextLoads() {
	}

}
