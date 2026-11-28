package pl.vistula.customers;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class FirstJavaCrudRestApplication {

    public static void main(String[] args) {
        SpringApplication.run(FirstJavaCrudRestApplication.class, args);
    }
}
