package com.example.bankcards;

import liquibase.integration.spring.SpringLiquibase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BankcardsApplication {

	public static void main(String[] args) {
		SpringApplication.run(BankcardsApplication.class, args);
	}


}
