package br.com.larissakcarvalho.digitalstore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada da aplicação — o equivalente ao {@code src/server.js} da
 * API em Node.
 *
 * <p>A anotação {@code @SpringBootApplication} faz três coisas de uma vez:
 * marca esta classe como configuração, liga a autoconfiguração do Spring Boot
 * (ele detecta o starter-web no classpath e sobe o servidor embutido sozinho)
 * e manda varrer este pacote e os subpacotes atrás de componentes
 * ({@code @RestController}, {@code @Service}, {@code @Repository}...).
 *
 * <p>No Express você monta tudo na mão: cria o app, registra middleware, sobe
 * o listen. Aqui a "mágica" é a anotação — o preço é precisar entender o que
 * ela faz por baixo, e é exatamente isso que este projeto serve pra aprender.
 */
@SpringBootApplication
public class DigitalStoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(DigitalStoreApplication.class, args);
    }
}
