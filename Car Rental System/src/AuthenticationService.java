import at.favre.lib.crypto.bcrypt.BCrypt;

public class AuthenticationService {

    private final UserRepository repository;

    public AuthenticationService(UserRepository repository) {
        this.repository = repository;
    }

    public boolean authenticate(String username, String password) {
        if (username == null || password == null
                || username.isBlank() || password.isEmpty()) {
            return false;
        }

        return repository.findPasswordHashByUsername(username)
                .map(hash -> BCrypt.verifyer()
                        .verify(password.toCharArray(), hash).verified)
                .orElse(false);
    }
}