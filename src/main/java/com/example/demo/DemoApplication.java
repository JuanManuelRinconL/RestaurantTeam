package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal de la aplicacion Spring Boot
 * 
 * Esta es la clase que inicia toda la aplicacion del sistema de gestion de restaurante.
 * La anotacion @SpringBootApplication combina tres anotaciones importantes:
 * - @Configuration: Marca la clase como fuente de configuracion de beans
 * - @EnableAutoConfiguration: Habilita la configuracion automatica de Spring Boot
 * - @ComponentScan: Escanea el paquete y subpaquetes en busca de componentes
 */
@SpringBootApplication
public class DemoApplication {

	/**
	 * Metodo principal que inicia la aplicacion Spring Boot
	 * 
	 * @param args Argumentos de linea de comandos pasados a la aplicacion
	 */
	public static void main(String[] args) {
		// Inicia la aplicacion Spring Boot
		// Crea el contexto de la aplicacion, configura todos los beans,
		// inicia el servidor web embebido y hace que la aplicacion este lista
		SpringApplication.run(DemoApplication.class, args);
	}

}
