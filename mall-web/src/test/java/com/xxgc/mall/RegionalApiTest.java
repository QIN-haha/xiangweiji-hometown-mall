package com.xxgc.mall;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xxgc.mall.domain.regional.ProvinceCatalog;
import com.xxgc.mall.service.RegionalCatalogService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:mall-regional;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "mall.captcha.enabled=false",
        "mall.amap.key=",
        "mall.ai.key="
})
class RegionalApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RegionalCatalogService catalogService;

    @Test
    void catalogContainsThirtyOneProvincesWithTenSpecialtiesEach() {
        List<ProvinceCatalog> catalogs = catalogService.allCatalogs();
        assertThat(catalogs).hasSize(31);
        Set<String> names = new HashSet<>();
        for (ProvinceCatalog catalog : catalogs) {
            assertThat(names.add(catalog.getName())).isTrue();
            assertThat(catalog.getSpecialties()).hasSize(10);
            assertThat(catalog.getSpecialties())
                    .allSatisfy(item -> {
                        assertThat(item.getName()).isNotBlank();
                        assertThat(item.getPlace()).isNotBlank();
                        assertThat(item.getReason()).isNotBlank();
                    });
        }
        assertThat(names).contains("北京", "河南", "四川", "新疆");
    }

    @Test
    void provinceCatalogAndProvinceFilterReturnExpectedData() throws Exception {
        JsonNode catalog = read(get("/api/regional/provinces"));
        assertThat(catalog.path("code").asInt()).isEqualTo(200);
        assertThat(catalog.path("data").path("provinceCount").asInt()).isEqualTo(31);
        assertThat(catalog.path("data").path("specialtyCount").asInt()).isEqualTo(310);
        assertThat(catalog.path("data").path("restaurantsPerProvince").asInt()).isEqualTo(20);

        JsonNode specialties = read(get("/api/regional/specialties?province=河南"));
        assertThat(specialties.path("data").path("province").path("name").asText())
                .isEqualTo("河南");
        assertThat(specialties.path("data").path("total").asInt()).isEqualTo(10);
        assertThat(specialties.path("data").path("specialties")).hasSize(10);
        assertThat(specialties.path("data").path("specialties").get(0).path("name").asText())
                .isNotBlank();
    }

    @Test
    void unknownProvinceReturnsBusinessNotFound() throws Exception {
        JsonNode body = read(get("/api/regional/specialties?province=不存在省"));
        assertThat(body.path("code").asInt()).isEqualTo(404);
    }

    @Test
    void restaurantAndAssistantFallBackWithoutExternalKeys() throws Exception {
        JsonNode restaurants = read(get("/api/regional/restaurants?province=河南"));
        assertThat(restaurants.path("code").asInt()).isEqualTo(200);
        assertThat(restaurants.path("data").path("available").asBoolean()).isFalse();
        assertThat(restaurants.path("data").path("status").asText()).isEqualTo("not_configured");
        assertThat(restaurants.path("data").path("message").asText()).isNotBlank();

        JsonNode answer = read(post("/api/assistant/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"province\":\"河南\",\"message\":\"推荐几种河南特产\"}"));
        assertThat(answer.path("code").asInt()).isEqualTo(200);
        assertThat(answer.path("data").path("mode").asText()).isEqualTo("local");
        assertThat(answer.path("data").path("answer").asText()).contains("智能助手尚未配置");
        assertThat(answer.path("data").path("suggestions")).hasSize(3);
    }

    @Test
    void assistantStreamStartsImmediatelyAndFallsBackWithoutExternalKeys() throws Exception {
        MvcResult started = mockMvc.perform(post("/api/assistant/chat/stream")
                        .accept(MediaType.TEXT_EVENT_STREAM)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"province\":\"河南\",\"message\":\"推荐几种河南特产\"}"))
                .andExpect(status().isOk())
                .andExpect(request().asyncStarted())
                .andReturn();

        MvcResult completed = mockMvc.perform(asyncDispatch(started))
                .andExpect(status().isOk())
                .andReturn();
        String content = completed.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        assertThat(content).contains("event:meta", "event:fallback", "智能助手尚未配置");
    }

    private JsonNode read(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder builder)
            throws Exception {
        String content = mockMvc.perform(builder).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        return objectMapper.readTree(content);
    }
}
