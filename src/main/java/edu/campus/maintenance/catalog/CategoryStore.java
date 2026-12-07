package edu.campus.maintenance.catalog;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryStore extends JpaRepository<Category, Long> {
    List<Category> findAllByOrderByNameAsc();
}
