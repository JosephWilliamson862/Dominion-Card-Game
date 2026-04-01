/** Entry point for the Spring Boot player server. Start this before running the harness with network players. */

package edu.brandeis.cosi103a.groupk.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Player server main. Start this before running the harness with network players.
 * Default: http://localhost:8080
 */
@SpringBootApplication
public class App {

    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }
}
