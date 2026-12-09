package vn.hcmute.web.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.hcmute.web.entity.Product;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByProductNameContainingIgnoreCase(String name);
    Page<Product> findByProductNameContainingIgnoreCase(String name, Pageable pageable);
    List<Product> findByCategory_CategoryId(Long categoryId);
}
