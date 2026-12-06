import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CarTest {

    @Test
    void shouldRejectNegativeCostPerDay() {
        Car car = new Car(
                0, "Toyota", "Corolla",
                "available", 300, null, null
        );

        assertThrows(IllegalArgumentException.class,
                () -> car.setCostPerDay(-100));
    }

    @Test
    void shouldRejectZeroCostPerDay() {
        Car car = new Car(
                0, "Toyota", "Corolla",
                "available", 300, null, null
        );

        assertThrows(IllegalArgumentException.class,
                () -> car.setCostPerDay(0));
    }

    @Test
    void shouldAcceptPositiveCostPerDay() {
        Car car = new Car(
                0, "Toyota", "Corolla",
                "available", 300, null, null
        );

        car.setCostPerDay(400);

        assertEquals(400, car.getCostPerDay());
    }
}