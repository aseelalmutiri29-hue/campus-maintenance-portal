package edu.campus.maintenance.requests;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface RequestStore extends JpaRepository<MaintenanceRequest, Long> {
    List<MaintenanceRequest> findByUserEmailOrderByCreatedAtDesc(String email);
    List<MaintenanceRequest> findAllByOrderByCreatedAtDesc();
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from MaintenanceRequest r where r.id = :id")
    Optional<MaintenanceRequest> findForUpdate(@Param("id") Long id);
}
