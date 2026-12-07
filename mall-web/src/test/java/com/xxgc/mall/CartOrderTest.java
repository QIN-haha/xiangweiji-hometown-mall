package com.xxgc.mall;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:mall-order;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "mall.captcha.enabled=false"
})
class CartOrderTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void buyerCanReadCartAndPlaceOrder() throws Exception {
        String token = login("buyer", "123456");

        JsonNode cart = read(get("/api/cart").header("Authorization", "Bearer " + token));
        assertThat(cart.get("code").asInt()).isEqualTo(200);
        assertThat(cart.path("data").size()).isGreaterThanOrEqualTo(2);

        String orderJson = "{\"addressId\":1,\"fromCart\":true,\"remark\":\"JUnit 下单\"}";
        JsonNode created = read(post("/api/orders").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(orderJson));
        assertThat(created.get("code").asInt()).isEqualTo(200);
        assertThat(created.path("data").size()).isGreaterThan(0);

        long orderId = created.path("data").get(0).asLong();
        JsonNode detail = read(get("/api/orders/" + orderId)
                .header("Authorization", "Bearer " + token));
        assertThat(detail.path("data").path("status").asInt()).isZero();

        JsonNode paid = read(post("/api/orders/" + orderId + "/pay")
                .header("Authorization", "Bearer " + token));
        assertThat(paid.get("code").asInt()).isEqualTo(200);

        JsonNode paidDetail = read(get("/api/orders/" + orderId)
                .header("Authorization", "Bearer " + token));
        assertThat(paidDetail.path("data").path("status").asInt()).isEqualTo(1);
    }

    private String login(String username, String password) throws Exception {
        String json = "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
        JsonNode body = read(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(json));
        assertThat(body.get("code").asInt()).isEqualTo(200);
        return body.path("data").path("token").asText();
    }

    private JsonNode read(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder builder)
            throws Exception {
        String content = mockMvc.perform(builder).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(content);
    }
}
