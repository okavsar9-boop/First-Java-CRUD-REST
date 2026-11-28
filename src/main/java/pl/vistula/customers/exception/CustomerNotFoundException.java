package pl.vistula.customers.exception;

/** Thrown when no customer with the requested id exists. Mapped to HTTP 404. */
public class CustomerNotFoundException extends RuntimeException {

    public CustomerNotFoundException(Long id) {
        super("Customer with id " + id + " was not found");
    }
}
