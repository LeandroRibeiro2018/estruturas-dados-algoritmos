package edaa.portal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Portal web das aulas: cada modulo de terminal (aula1 ... aula14, provas)
 * e compilado e executado como esta, e a saida aparece formatada na pagina.
 * A Aula 14 tambem tem laboratorios interativos (pacote lab).
 */
@SpringBootApplication
public class PortalApplication {

    public static void main(String[] args) {
        SpringApplication.run(PortalApplication.class, args);
    }
}
