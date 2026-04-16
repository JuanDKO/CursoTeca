package application;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

// @SpringBootApplication indica que esta es la clase principal de Spring Boot.
// 'scanBasePackages' le dice a Spring en qué carpetas debe buscar Componentes, Servicios, Repositorios, etc.
// Es necesario porque el Frontend y Backend tienen paquetes separados.
@SpringBootApplication(scanBasePackages = {"service", "repositorios", "Mappers", "clases", "application", "controladores", "DTOs"})
@EnableJpaRepositories(basePackages = {"repositorios"})
@EntityScan(basePackages = {"clases"})
public class App {
    public static void main(String[] args) {
        // En lugar de arrancar Spring directamente aquí, delegamos el inicio a la clase Main de JavaFX
        // para respetar el ciclo de vida gráfico (UI Thread) requerido por JavaFX.
        Main.main(args);
    }
}
