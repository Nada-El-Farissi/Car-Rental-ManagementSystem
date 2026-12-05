import java.util.List;
import java.util.Optional;

public interface CarRepository {

    List<Car> findAll();

    Optional<Car> findById(int id);

    void save(Car car);

    void update(Car car);

    void delete(int id);
    void markAsAvailable(int id);
}