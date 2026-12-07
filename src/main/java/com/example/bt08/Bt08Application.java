package com.example.bt08;

import com.example.bt08.config.StorageProperties;
import com.example.bt08.service.IStorageService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableConfigurationProperties(StorageProperties.class)
public class Bt08Application {

	public static void main(String[] args) {
		SpringApplication.run(Bt08Application.class, args);
	}

	@Bean
	CommandLineRunner initializeStorage(IStorageService storageService) {
		return args -> storageService.init();
	}
}
