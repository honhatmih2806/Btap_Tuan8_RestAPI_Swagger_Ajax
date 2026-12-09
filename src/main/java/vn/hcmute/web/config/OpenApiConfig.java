package vn.hcmute.web.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("HCMUTE Week 8 - Category & Product RESTful API")
                        .version("3.0.0")
                        .description("CRUD RESTful API for Category and Product using Spring Boot 3, Swagger 3 (OpenAPI 3), and AJAX")
                        .contact(new Contact()
                                .name("Student HCMUTE")
                                .email("student@hcmute.edu.vn"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")));
    }
}
