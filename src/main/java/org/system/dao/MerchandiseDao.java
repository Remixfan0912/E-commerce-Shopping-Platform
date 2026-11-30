package org.system.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.system.model.Category;
import org.system.model.Merchandise;

import java.util.List;
import java.util.Optional;

public interface MerchandiseDao extends JpaRepository<Merchandise, String> {

    Optional<Merchandise> findMerchandiseById(String id);
    Page<Merchandise> findByCategoryIn(List<Category> categories, Pageable pageable);
}

