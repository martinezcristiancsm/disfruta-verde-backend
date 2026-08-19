package com.gestion.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class BackendApplication {

	public static void main(String[] args) {
		// El JVM en Windows reporta "America/Buenos_Aires" (alias legacy) como zona por
		// defecto, que el tzdata reducido de la imagen oficial de Postgres no reconoce
		// (solo tiene "America/Argentina/Buenos_Aires"). Se fuerza UTC para evitar el
		// error de conexión "invalid value for parameter TimeZone".
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
		SpringApplication.run(BackendApplication.class, args);
	}

}
