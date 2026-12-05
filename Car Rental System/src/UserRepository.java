import java.util.Optional;

public interface UserRepository {
    Optional<String> findPasswordHashByUsername(String username);
}