package com.xxgc.mall;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:mall-product;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "mall.captcha.enabled=false"
})
class ProductApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void productSearchReturnsPagedData() throws Exception {
        JsonNode body = read("/api/products?pageNum=1&pageSize=8&sort=sales");
        assertThat(body.get("code").asInt()).isEqualTo(200);
        assertThat(body.path("data").path("total").asInt()).isGreaterThanOrEqualTo(20);
        assertThat(body.path("data").path("records")).isNotEmpty();
    }

    @Test
    void hotProductsAndCategoriesAreAvailable() throws Exception {
        assertThat(read("/api/products/hot?limit=4").path("data").size()).isEqualTo(4);
        assertThat(read("/api/products/categories").path("data").size()).isGreaterThan(0);
        assertThat(read("/api/products/banners").path("data").size()).isGreaterThan(0);
    }

    @Test
    void productDetailContainsShopAndCategory() throws Exception {
        JsonNode detail = read("/api/products/1").path("data");
        assertThat(detail.path("name").asText()).isEqualTo("原阳黄金晴大米");
        assertThat(detail.path("shopName").asText()).isNotBlank();
        assertThat(detail.path("categoryName").asText()).isEqualTo("粮油米面");
    }

    @Test
    void missingProductReturnsNotFoundCode() throws Exception {
        JsonNode body = read("/api/products/99999");
        assertThat(body.get("code").asInt()).isEqualTo(404);
    }

    private JsonNode read(String url) throws Exception {
        String content = mockMvc.perform(get(url)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        return objectMapper.readTree(content);
    }
}
