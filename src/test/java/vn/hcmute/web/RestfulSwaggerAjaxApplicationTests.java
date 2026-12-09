package vn.hcmute.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class RestfulSwaggerAjaxApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testSwaggerOpenApiDocsAccessible() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists())
                .andExpect(jsonPath("$.paths['/api/category']").exists())
                .andExpect(jsonPath("$.paths['/api/product']").exists());
    }

    @Test
    void testCategoryCrudApi() throws Exception {
        // Create
        String createBody = "{\"categoryName\":\"Tablet\",\"icon\":\"tablet.png\"}";
        MvcResult createResult = mockMvc.perform(post("/api/category")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.body.categoryName").value("Tablet"))
                .andReturn();

        JsonNode created = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long id = created.get("body").get("categoryId").asLong();

        // Read
        mockMvc.perform(get("/api/category/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.categoryName").value("Tablet"));

        // Update
        String updateBody = "{\"categoryName\":\"Tablet Pro\",\"icon\":\"tablet-pro.png\"}";
        mockMvc.perform(put("/api/category/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.categoryName").value("Tablet Pro"));

        // Delete
        mockMvc.perform(delete("/api/category/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true));
    }

    @Test
    void testProductCrudApi() throws Exception {
        // Get first seeded category id
        MvcResult catRes = mockMvc.perform(get("/api/category"))
                .andExpect(status().isOk())
                .andReturn();
        long catId = objectMapper.readTree(catRes.getResponse().getContentAsString())
                .get("body").get(0).get("categoryId").asLong();

        // Create
        String createBody = String.format(
                "{\"productName\":\"Test Mouse\",\"quantity\":5,\"unitPrice\":500000,\"images\":\"mouse.png\",\"description\":\"Test\",\"discount\":0,\"status\":1,\"categoryId\":%d}",
                catId);
        MvcResult createResult = mockMvc.perform(post("/api/product")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.body.productName").value("Test Mouse"))
                .andReturn();

        long id = objectMapper.readTree(createResult.getResponse().getContentAsString())
                .get("body").get("productId").asLong();

        // Update
        String updateBody = String.format(
                "{\"productName\":\"Test Mouse V2\",\"quantity\":8,\"unitPrice\":600000,\"images\":\"mouse2.png\",\"description\":\"Updated\",\"discount\":10,\"status\":1,\"categoryId\":%d}",
                catId);
        mockMvc.perform(put("/api/product/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.productName").value("Test Mouse V2"));

        // Delete
        mockMvc.perform(delete("/api/product/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true));
    }

    @Test
    void testThymeleafViewsLoad() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/categories")).andExpect(status().isOk());
        mockMvc.perform(get("/products")).andExpect(status().isOk());
    }
}
