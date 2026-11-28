package pl.vistula.customers.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import pl.vistula.customers.model.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /** Case-insensitive "contains" match on first name, last name or "first last". */
    @Query("""
            select c from Customer c
            where lower(c.firstName) like lower(concat('%', :name, '%'))
               or lower(c.lastName)  like lower(concat('%', :name, '%'))
               or lower(concat(c.firstName, ' ', c.lastName)) like lower(concat('%', :name, '%'))
            order by c.id
            """)
    List<Customer> searchByName(@Param("name") String name);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
