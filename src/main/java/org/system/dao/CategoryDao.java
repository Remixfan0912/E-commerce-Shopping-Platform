package org.system.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.system.model.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryDao extends JpaRepository<Category, String> {

    Optional<Category> findCategoryById(String id);
    List<Category> findCategoryByParent(Category parent);
}
