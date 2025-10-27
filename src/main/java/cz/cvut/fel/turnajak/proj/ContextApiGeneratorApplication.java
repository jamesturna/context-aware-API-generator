package cz.cvut.fel.turnajak.proj;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "cz.cvut.fel.turnajak.proj")
public class ContextApiGeneratorApplication {

    public static void main(String[] args) {
        SpringApplication.run(ContextApiGeneratorApplication.class, args);
    }

}
