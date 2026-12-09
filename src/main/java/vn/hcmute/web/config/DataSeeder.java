package vn.hcmute.web.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import vn.hcmute.web.entity.Category;
import vn.hcmute.web.entity.Product;
import vn.hcmute.web.repository.CategoryRepository;
import vn.hcmute.web.repository.ProductRepository;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            Category c1 = categoryRepository.save(new Category(null, "Laptop", "https://cdn-icons-png.flaticon.com/512/428/428001.png", null));
            Category c2 = categoryRepository.save(new Category(null, "Smartphone", "https://cdn-icons-png.flaticon.com/512/644/644458.png", null));
            Category c3 = categoryRepository.save(new Category(null, "Accessories", "https://cdn-icons-png.flaticon.com/512/2933/2933245.png", null));

            productRepository.saveAll(List.of(
                    new Product(null, "MacBook Air M3", 15, 27990000, "https://via.placeholder.com/120?text=MacBook", "Apple MacBook Air 13 inch M3", 5, LocalDateTime.now(), (short) 1, c1),
                    new Product(null, "Dell XPS 13", 10, 32500000, "https://via.placeholder.com/120?text=DellXPS", "Dell XPS 13 Ultrabook", 10, LocalDateTime.now(), (short) 1, c1),
                    new Product(null, "iPhone 16 Pro", 25, 28990000, "https://via.placeholder.com/120?text=iPhone16", "Apple iPhone 16 Pro 256GB", 0, LocalDateTime.now(), (short) 1, c2),
                    new Product(null, "Samsung Galaxy S24", 20, 21500000, "https://via.placeholder.com/120?text=GalaxyS24", "Samsung Galaxy S24 5G", 8, LocalDateTime.now(), (short) 1, c2),
                    new Product(null, "Logitech MX Master 3S", 50, 2350000, "https://via.placeholder.com/120?text=MXMaster", "Wireless ergonomic mouse", 15, LocalDateTime.now(), (short) 1, c3)
            ));
        }
    }
}
