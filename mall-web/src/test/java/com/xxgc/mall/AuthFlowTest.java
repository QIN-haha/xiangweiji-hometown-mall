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
        "spring.datasource.url=jdbc:h2:mem:mall-auth;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "mall.captcha.enabled=false"
})
class AuthFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void loginWithWrongPasswordIsRejected() throws Exception {
        JsonNode body = postJson("/api/auth/login", "{\"username\":\"buyer\",\"password\":\"bad-password\"}");
        assertThat(body.get("code").asInt()).isEqualTo(1001);
    }

    @Test
    void loginAndReadCurrentUser() throws Exception {
        JsonNode login = postJson("/api/auth/login", "{\"username\":\"buyer\",\"password\":\"123456\"}");
        assertThat(login.get("code").asInt()).isEqualTo(200);
        String token = login.path("data").path("token").asText();
        assertThat(token).isNotBlank();

        JsonNode me = readJson(get("/api/auth/me").header("Authorization", "Bearer " + token));
        assertThat(me.get("code").asInt()).isEqualTo(200);
        assertThat(me.path("data").path("username").asText()).isEqualTo("buyer");
        assertThat(me.path("data").path("realName").asText()).isEqualTo("林小满");
    }

    @Test
    void registerThenLogin() throws Exception {
        String username = "ju" + System.currentTimeMillis();
        JsonNode register = postJson("/api/auth/register",
                "{\"username\":\"" + username + "\",\"password\":\"abc12345\",\"realName\":\"测试买家\",\"phone\":\"13900001111\"}");
        assertThat(register.get("code").asInt()).isEqualTo(200);

        JsonNode login = postJson("/api/auth/login",
                "{\"username\":\"" + username + "\",\"password\":\"abc12345\"}");
        assertThat(login.get("code").asInt()).isEqualTo(200);
        assertThat(login.path("data").path("role").asText()).isEqualTo("BUYER");
    }

    private JsonNode postJson(String url, String json) throws Exception {
        String content = mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk()).andReturn().getResponse()
                .getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        return objectMapper.readTree(content);
    }

    private JsonNode readJson(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder builder)
            throws Exception {
        String content = mockMvc.perform(builder).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        return objectMapper.readTree(content);
    }
}
