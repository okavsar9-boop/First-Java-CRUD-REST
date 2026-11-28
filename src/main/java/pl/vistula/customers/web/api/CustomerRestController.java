package pl.vistula.customers.web.api;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import pl.vistula.customers.model.Customer;
import pl.vistula.customers.model.CustomerRequest;
import pl.vistula.customers.service.CustomerService;

/** REST API for customers. Requests and responses are JSON. */
@RestController
@RequestMapping("/api/customers")
@Tag(name = "Customers", description = "CRUD operations on customers")
public class CustomerRestController {

    private final CustomerService service;

    public CustomerRestController(CustomerService service) {
        this.service = service;
    }

    /** GET /api/customers  or  GET /api/customers?name=John  ->  200 OK */
    @GetMapping
    @Operation(summary = "List customers, optionally filtered by name")
    public List<Customer> getAll(@RequestParam(required = false) String name) {
        return service.findAll(name);
    }

    /** GET /api/customers/{id}  ->  200 OK, or 404 Not Found */
    @GetMapping("/{id}")
    @Operation(summary = "Get one customer by id")
    public Customer getById(@PathVariable Long id) {
        return service.getById(id);
    }

    /** POST /api/customers  ->  201 Created + Location header, or 400 Bad Request */
    @PostMapping
    @Operation(summary = "Create a customer")
    public ResponseEntity<Customer> create(@Valid @RequestBody CustomerRequest request) {
        Customer created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    /** PUT /api/customers/{id}  ->  200 OK, 400 Bad Request or 404 Not Found */
    @PutMapping("/{id}")
    @Operation(summary = "Replace the data of an existing customer")
    public Customer update(@PathVariable Long id, @Valid @RequestBody CustomerRequest request) {
        return service.update(id, request);
    }

    /** DELETE /api/customers/{id}  ->  204 No Content, or 404 Not Found */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a customer")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
