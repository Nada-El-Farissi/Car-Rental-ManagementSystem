import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;
import java.sql.*;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class MySQLCarRepositoryTest {

    private final CarRepository repository =
            new MySQLCarRepository();

    @Test
    void shouldRetrieveCars() {
        assumeTrue("jdbc:mysql://localhost/rentcar_test_db"
                .equals(System.getenv("DB_URL")));

        List<Car> cars = repository.findAll();

        assertNotNull(cars);
    }

    @Test
    void shouldPerformCarCRUD() {
        assumeTrue("jdbc:mysql://localhost/rentcar_test_db"
                .equals(System.getenv("DB_URL")));

        String brand = "Test-" + UUID.randomUUID();

        Car car = new Car(
                0, brand, "Corolla",
                "available", 300, null, null
        );

        repository.save(car);

        Car saved = repository.findAll().stream()
                .filter(c -> brand.equals(c.getBrand()))
                .findFirst()
                .orElseThrow();

        try {
            int id = saved.getId();

            // Test retrieval
            assertTrue(repository.findById(id).isPresent());
            assertEquals(300, saved.getCostPerDay());

            // Test update
            saved.setCostPerDay(350);
            saved.setStatus("rented");
            repository.update(saved);

            Car updated = repository.findById(id).orElseThrow();

            assertEquals(350, updated.getCostPerDay());
            assertEquals("available", updated.getStatus());

            // Test availability
            repository.markAsAvailable(id);

            Car available = repository.findById(id).orElseThrow();

            assertEquals("available", available.getStatus());
            assertNull(available.getCustomerId());

            // Test deletion
            repository.delete(id);

            assertTrue(repository.findById(id).isEmpty());

        } finally {
            repository.delete(saved.getId());
        }
    }
    @Test
    void shouldRemoveRenterWhenMarkingCarAsAvailable()
            throws SQLException {

        assumeTrue("jdbc:mysql://localhost/rentcar_test_db"
                .equals(System.getenv("DB_URL")));

        String name = "Test-" + UUID.randomUUID();
        LocalDateTime rentalDate =
                LocalDateTime.of(2026, 12, 1, 10, 0);

        int customerId = 0;
        int carId = 0;

        try (Connection con = DatabaseConnection.getConnection()) {

            try (PreparedStatement pst = con.prepareStatement(
                    "INSERT INTO customers (name) VALUES (?)",
                    Statement.RETURN_GENERATED_KEYS)) {

                pst.setString(1, name);
                pst.executeUpdate();

                try (ResultSet rs = pst.getGeneratedKeys()) {
                    assertTrue(rs.next());
                    customerId = rs.getInt(1);
                }
            }

            try (PreparedStatement pst = con.prepareStatement(
                    """
                    INSERT INTO cars
                    (brand, model, status, costperday,
                     custid, lastrentdate)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """,
                    Statement.RETURN_GENERATED_KEYS)) {

                pst.setString(1, "Toyota");
                pst.setString(2, "Corolla");
                pst.setString(3, "rented");
                pst.setInt(4, 300);
                pst.setInt(5, customerId);
                pst.setTimestamp(6, Timestamp.valueOf(rentalDate));
                pst.executeUpdate();

                try (ResultSet rs = pst.getGeneratedKeys()) {
                    assertTrue(rs.next());
                    carId = rs.getInt(1);
                }
            }

            Car rented = repository.findById(carId).orElseThrow();

            assertEquals(customerId, rented.getCustomerId());
            assertEquals(name, rented.getRenterName());

            repository.markAsAvailable(carId);

            Car available = repository.findById(carId).orElseThrow();

            assertEquals("available", available.getStatus());
            assertNull(available.getCustomerId());
            assertNull(available.getRenterName());
            assertEquals(rentalDate, available.getLastRentDate());

        } finally {
            if (carId != 0) {
                repository.delete(carId);
            }

            if (customerId != 0) {
                new MySQLCustomerRepository().delete(customerId);
            }
        }
    }
    @Test
    void shouldBookCarAndPreventDoubleBooking()
            throws SQLException {

        assumeTrue("jdbc:mysql://localhost/rentcar_test_db"
                .equals(System.getenv("DB_URL")));

        String name = "Test-" + UUID.randomUUID();
        int customerId = 0;
        int carId = 0;

        try (Connection con = DatabaseConnection.getConnection()) {

            try (PreparedStatement pst = con.prepareStatement(
                    "INSERT INTO customers (name) VALUES (?)",
                    Statement.RETURN_GENERATED_KEYS)) {

                pst.setString(1, name);
                pst.executeUpdate();

                try (ResultSet rs = pst.getGeneratedKeys()) {
                    assertTrue(rs.next());
                    customerId = rs.getInt(1);
                }
            }

            String brand = "Test-" + UUID.randomUUID();

            repository.save(new Car(
                    0, brand, "Corolla",
                    "available", 300, null, null
            ));

            Car car = repository.findAll().stream()
                    .filter(c -> brand.equals(c.getBrand()))
                    .findFirst()
                    .orElseThrow();

            carId = car.getId();

            RentalService service = new RentalService(
                    repository, new MySQLCustomerRepository());

            final int cid = carId;
            final int uid = customerId;

            // Verify that the car is initially available
            assertTrue(repository.findAvailableCars().stream()
                    .anyMatch(c -> c.getId() == cid));

            // Reject invalid customer ID
            assertThrows(IllegalArgumentException.class,
                    () -> service.bookCar(cid, -1));

            // Successful booking
            service.bookCar(cid, uid);

            Car booked = repository.findById(cid).orElseThrow();

            assertEquals("booked", booked.getStatus());
            assertEquals(uid, booked.getCustomerId());
            assertNotNull(booked.getLastRentDate());

            // Booked car must disappear from available cars
            assertFalse(repository.findAvailableCars().stream()
                    .anyMatch(c -> c.getId() == cid));

            // Prevent double booking
            assertThrows(IllegalStateException.class,
                    () -> service.bookCar(cid, uid));

            // Return the car
            repository.markAsAvailable(cid);

            assertTrue(repository.findAvailableCars().stream()
                    .anyMatch(c -> c.getId() == cid));

        } finally {
            if (carId != 0) {
                repository.delete(carId);
            }

            if (customerId != 0) {
                new MySQLCustomerRepository().delete(customerId);
            }
        }
    }
}