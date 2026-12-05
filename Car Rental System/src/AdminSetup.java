import at.favre.lib.crypto.bcrypt.BCrypt;
import java.sql.*;
import javax.swing.*;

public class AdminSetup {

    public static void main(String[] args) {

        String username = JOptionPane.showInputDialog("Enter admin username:");

        JPasswordField passwordField = new JPasswordField();

        int result = JOptionPane.showConfirmDialog(
                null, passwordField, "Enter admin password",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION
                || username == null || username.isBlank()
                || passwordField.getPassword().length == 0) {
            return;
        }

        String hash = BCrypt.withDefaults()
                .hashToString(12, passwordField.getPassword());

        String sql = "INSERT INTO users (username, password_hash) VALUES (?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, username);
            pst.setString(2, hash);
            pst.executeUpdate();

            System.out.println("Administrator created successfully.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
