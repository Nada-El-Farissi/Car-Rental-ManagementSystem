import org.junit.jupiter.api.Test;
import at.favre.lib.crypto.bcrypt.BCrypt;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

class AuthenticationServiceTest {

    private final String hash =
            BCrypt.withDefaults().hashToString(12, "abc123".toCharArray());

    private final UserRepository repository = username ->
            "admin".equals(username)
                    ? Optional.of(hash)
                    : Optional.empty();

    private final AuthenticationService service =
            new AuthenticationService(repository);

    @Test
    void shouldAcceptValidCredentials() {
        assertTrue(service.authenticate("admin", "abc123"));
    }

    @Test
    void shouldRejectInvalidPassword() {
        assertFalse(service.authenticate("admin", "wrong"));
    }

    @Test
    void shouldRejectInvalidUsername() {
        assertFalse(service.authenticate("wrong", "abc123"));
    }

    @Test
    void shouldRejectEmptyCredentials() {
        assertFalse(service.authenticate("", ""));
    }
}