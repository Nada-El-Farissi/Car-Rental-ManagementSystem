import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.*;
import java.util.UUID;

class MySQLCustomerRepositoryTest {

    private final CustomerRepository repository =
            new MySQLCustomerRepository();

    @Test
    void shouldRetrieveCustomers() {
        assumeTrue("jdbc:mysql://localhost/rentcar_test_db"
                .equals(System.getenv("DB_URL")));

        assertNotNull(repository.findAll());
    }
    @Test
    void shouldPerformCustomerCRUD() {
        assumeTrue("jdbc:mysql://localhost/rentcar_test_db"
                .equals(System.getenv("DB_URL")));

        String name = "Test-" + UUID.randomUUID().toString();

        repository.save(new Customer(0, name, "0600000000", "Test address"));

        Customer customer = repository.findAll().stream()
                .filter(c -> name.equals(c.getName()))
                .findFirst()
                .orElseThrow();

        int id = customer.getId();

        try {
            // Test search
            assertTrue(repository.findById(id).isPresent());

            // Test update
            repository.update(new Customer(
                    id, "Updated", "0600000000", "New address"));

            assertEquals("Updated",
                    repository.findById(id).orElseThrow().getName());

            // Test deletion
            repository.delete(id);

            assertTrue(repository.findById(id).isEmpty());

        } finally {
            repository.delete(id);
        }
    }
}