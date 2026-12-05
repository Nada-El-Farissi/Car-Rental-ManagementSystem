import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySQLCarRepository implements CarRepository {

    public List<Car> findAll() {
        String sql = """
                SELECT cars.*, customers.name AS renter_name
                FROM cars
                LEFT JOIN customers ON cars.custid = customers.custid
                """;

        List<Car> cars = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                cars.add(readCar(rs));
            }

            return cars;

        } catch (SQLException e) {
            throw new IllegalStateException("Failed to retrieve cars", e);
        }
    }

    public Optional<Car> findById(int id) {
        String sql = """
                SELECT cars.*, customers.name AS renter_name
                FROM cars
                LEFT JOIN customers ON cars.custid = customers.custid
                WHERE cars.carid = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, id);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(readCar(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Failed to find car", e);
        }
    }

    public void save(Car car) {
        String sql = """
                INSERT INTO cars (brand, model, status, costperday)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, car.getBrand());
            pst.setString(2, car.getModel());
            pst.setString(3, car.getStatus());
            pst.setObject(4, car.getCostPerDay(), Types.INTEGER);

            pst.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save car", e);
        }
    }

    public void update(Car car) {
        String sql = """
                UPDATE cars
                SET brand = ?, model = ?, status = ?, costperday = ?
                WHERE carid = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, car.getBrand());
            pst.setString(2, car.getModel());
            pst.setString(3, car.getStatus());
            pst.setObject(4, car.getCostPerDay(), Types.INTEGER);
            pst.setInt(5, car.getId());

            pst.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("Failed to update car", e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM cars WHERE carid = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, id);
            pst.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("Failed to delete car", e);
        }
    }

    public void markAsAvailable(int id) {
        String sql = """
                UPDATE cars
                SET status = ?, custid = NULL
                WHERE carid = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, "available");
            pst.setInt(2, id);
            pst.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to mark car as available", e);
        }
    }
    private Car readCar(ResultSet rs) throws SQLException {
        Timestamp lastRentDate = rs.getTimestamp("lastrentdate");

        return new Car(
                rs.getInt("carid"),
                rs.getString("brand"),
                rs.getString("model"),
                rs.getString("status"),
                rs.getObject("costperday", Integer.class),
                rs.getObject("custid", Integer.class),
                lastRentDate == null ? null : lastRentDate.toLocalDateTime(),
                rs.getString("renter_name")
        );
    }
}