package dev.pp.historyweb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class HistoryWebApplication {

	public static void main(String[] args) {
		SpringApplication.run(HistoryWebApplication.class, args);
		HelloWorld.greet();
	}

}
