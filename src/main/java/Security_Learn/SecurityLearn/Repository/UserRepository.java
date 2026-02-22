package Security_Learn.SecurityLearn.Repository;

import Security_Learn.SecurityLearn.Entity.user;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<user,Long> {
    Optional<user> findByEmail(String email);

}
