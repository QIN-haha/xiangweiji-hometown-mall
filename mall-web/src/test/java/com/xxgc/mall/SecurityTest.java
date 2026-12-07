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
        "spring.datasource.url=jdbc:h2:mem:mall-security;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "mall.captcha.enabled=false"
})
class SecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void cartRequiresLogin() throws Exception {
        JsonNode body = read(get("/api/cart"));
        assertThat(body.get("code").asInt()).isEqualTo(401);
    }

    @Test
    void buyerCannotOpenAdminConsole() throws Exception {
        String token = login("buyer", "123456");
        JsonNode body = read(get("/api/admin/dashboard").header("Authorization", "Bearer " + token));
        assertThat(body.get("code").asInt()).isEqualTo(403);
    }

    @Test
    void adminCanOpenAdminConsole() throws Exception {
        String token = login("admin", "123456");
        JsonNode body = read(get("/api/admin/dashboard").header("Authorization", "Bearer " + token));
        assertThat(body.get("code").asInt()).isEqualTo(200);
        assertThat(body.path("data").path("userCount").asInt()).isGreaterThan(0);
    }

    private String login(String username, String password) throws Exception {
        String json = "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
        JsonNode body = read(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(json));
        return body.path("data").path("token").asText();
    }

    private JsonNode read(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder builder)
            throws Exception {
        String content = mockMvc.perform(builder).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(content);
    }
}
