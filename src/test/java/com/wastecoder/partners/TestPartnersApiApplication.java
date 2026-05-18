package com.wastecoder.partners;

import org.springframework.boot.SpringApplication;

public class TestPartnersApiApplication {

	public static void main(String[] args) {
		SpringApplication.from(PartnersApiApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
