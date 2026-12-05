import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySQLCustomerRepository implements CustomerRepository {

    @Override
    public List<Customer> findAll() {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT custid, name, contact, address FROM customers";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                customers.add(readCustomer(rs));
            }

            return customers;

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load customers", e);
        }
    }

    @Override
    public Optional<Customer> findById(int id) {
        String sql = "SELECT custid, name, contact, address FROM customers WHERE custid = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, id);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(readCustomer(rs));
                }
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to find customer", e);
        }
    }

    @Override
    public void save(Customer customer) {
        String sql = "INSERT INTO customers(name, contact, address) VALUES (?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, customer.getName());
            pst.setString(2, customer.getContact());
            pst.setString(3, customer.getAddress());
            pst.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to save customer", e);
        }
    }

    @Override
    public void update(Customer customer) {
        String sql = "UPDATE customers SET name = ?, contact = ?, address = ? WHERE custid = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, customer.getName());
            pst.setString(2, customer.getContact());
            pst.setString(3, customer.getAddress());
            pst.setInt(4, customer.getId());
            pst.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to update customer", e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM customers WHERE custid = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, id);
            pst.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to delete customer", e);
        }
    }

    private Customer readCustomer(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getInt("custid"),
                rs.getString("name"),
                rs.getString("contact"),
                rs.getString("address")
        );
    }
}