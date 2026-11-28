package pl.vistula.customers.exception;

/** Thrown when an email address is already used by another customer. Mapped to HTTP 409. */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("A customer with email '" + email + "' already exists");
    }
}
