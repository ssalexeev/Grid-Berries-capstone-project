package org.capstone.catalogservice.repository.jpa;

import org.capstone.catalogservice.domain.Category;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository

public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsByName(String name);

    @Query("""
            select c 
            from Category c
            where c.parentCategory is null                
            """)
    List<Category> findRootCategories();

    @Query("""
            
            select category
            from Category category
            where (:parentCategoryId is null and category.parentCategory is null)
               or category.parentCategory.id = :parentCategoryId
            """)
    List<Category> findByParentCategoryId(@Param("parentCategoryId") Long parentCategoryId);

    @Query("""
            select category
            from Category category
            join category.products product
            where product.id = :productId
            order by category.id
            """)
    List<Category> findByProductId(@Param("productId") Long productId);


    Set<Category> findAllById(Long id);
}
