package pl.vistula.customers.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import pl.vistula.customers.model.Customer;
import pl.vistula.customers.repository.CustomerRepository;

/** Inserts sample customers (ids 1-5) when the database is empty, so every example works at once. */
@Configuration
public class SampleDataLoader {

    @Bean
    CommandLineRunner loadSampleCustomers(CustomerRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }
            repository.save(new Customer("John", "Smith", "john.smith@example.com"));
            repository.save(new Customer("Anna", "Kowalska", "anna.kowalska@example.com"));
            repository.save(new Customer("Johnny", "Walker", "johnny.walker@example.com"));
            repository.save(new Customer("Maria", "Nowak", "maria.nowak@example.com"));
            repository.save(new Customer("Piotr", "Wisniewski", "piotr.wisniewski@example.com"));
        };
    }
}
