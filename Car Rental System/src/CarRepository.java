import java.util.List;
import java.util.Optional;

public interface CarRepository {

    List<Car> findAll();

    Optional<Car> findById(int id);
    List<Car> findAvailableCars();

    void save(Car car);

    void update(Car car);

    void delete(int id);
    void markAsAvailable(int id);
    boolean bookCar(int carId, int customerId);
}