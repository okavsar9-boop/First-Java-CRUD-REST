package pl.vistula.customers.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import pl.vistula.customers.repository.CustomerRepository;

@RestController
public class CustomerStatisticsController {
    private final CustomerRepository repository;

    public CustomerStatisticsController(CustomerRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/api/customers/statistics")
    public CustomerStatistics statistics() {
        return new CustomerStatistics(repository.count(), "64613");
    }

    public record CustomerStatistics(long totalCustomers, String contributorStudentId) {}
}
