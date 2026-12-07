package edu.campus.maintenance.accounts;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserStore extends JpaRepository<CampusUser, Long> {
    Optional<CampusUser> findByEmail(String email);
    boolean existsByEmail(String email);
}
