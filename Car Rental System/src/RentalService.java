public class RentalService {

    private final CarRepository carRepository;
    private final CustomerRepository customerRepository;

    public RentalService(CarRepository carRepository,
                         CustomerRepository customerRepository) {
        this.carRepository = carRepository;
        this.customerRepository = customerRepository;
    }

    public void bookCar(int carId, int customerId) {

        if (carId <= 0 || customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid car or customer ID.");
        }

        if (customerRepository.findById(customerId).isEmpty()) {
            throw new IllegalArgumentException(
                    "Customer not found.");
        }

        if (!carRepository.bookCar(carId, customerId)) {
            throw new IllegalStateException(
                    "Car does not exist or is not available.");
        }
    }
}