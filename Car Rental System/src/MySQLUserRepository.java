import java.sql.*;
import java.util.Optional;

public class MySQLUserRepository implements UserRepository {

    @Override
    public Optional<String> findPasswordHashByUsername(String username) {

        String sql = "SELECT password_hash FROM users WHERE username = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, username);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(rs.getString("password_hash"));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to retrieve user", e);
        }
    }
}
