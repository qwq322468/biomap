package com.example.biomap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class BiomapApplication {

	public static void main(String[] args) {
		SpringApplication.run(BiomapApplication.class, args);
	}

}
