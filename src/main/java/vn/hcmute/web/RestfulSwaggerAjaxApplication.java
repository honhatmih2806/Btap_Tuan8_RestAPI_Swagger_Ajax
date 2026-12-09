package vn.hcmute.web;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import vn.hcmute.web.config.StorageProperties;
import vn.hcmute.web.service.IStorageService;

@SpringBootApplication
@EnableConfigurationProperties(StorageProperties.class)
public class RestfulSwaggerAjaxApplication {
    public static void main(String[] args) {
        SpringApplication.run(RestfulSwaggerAjaxApplication.class, args);
    }

    @Bean
    CommandLineRunner initStorage(IStorageService storageService) {
        return args -> storageService.init();
    }
}
