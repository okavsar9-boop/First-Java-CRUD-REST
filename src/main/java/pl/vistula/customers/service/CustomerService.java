package pl.vistula.customers.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pl.vistula.customers.exception.CustomerNotFoundException;
import pl.vistula.customers.exception.DuplicateEmailException;
import pl.vistula.customers.model.Customer;
import pl.vistula.customers.model.CustomerRequest;
import pl.vistula.customers.repository.CustomerRepository;

/**
 * All business logic lives here. The REST controller and the web-GUI controller both call
 * this class, so the API and the GUI always operate on exactly the same data and rules.
 */
@Service
@Transactional(readOnly = true)
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    /** Returns all customers, or only those matching {@code name} when it is not blank. */
    public List<Customer> findAll(String name) {
        if (name == null || name.isBlank()) {
            return repository.findAll(Sort.by("id"));
        }
        return repository.searchByName(name.trim());
    }

    public Customer getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
    }

    @Transactional
    public Customer create(CustomerRequest request) {
        if (repository.existsByEmailIgnoreCase(request.email().trim())) {
            throw new DuplicateEmailException(request.email());
        }
        return repository.save(new Customer(
                request.firstName().trim(), request.lastName().trim(), request.email().trim()));
    }

    @Transactional
    public Customer update(Long id, CustomerRequest request) {
        Customer customer = getById(id);
        if (repository.existsByEmailIgnoreCaseAndIdNot(request.email().trim(), id)) {
            throw new DuplicateEmailException(request.email());
        }
        customer.setFirstName(request.firstName().trim());
        customer.setLastName(request.lastName().trim());
        customer.setEmail(request.email().trim());
        return customer; // managed entity: saved automatically when the transaction commits
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getById(id));
    }
}
