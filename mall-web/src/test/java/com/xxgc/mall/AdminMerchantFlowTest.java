package com.xxgc.mall;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:mall-workflows;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "mall.captcha.enabled=false"
})
class AdminMerchantFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @Order(1)
    void adminCanMaintainPlatformData() throws Exception {
        String token = login("admin", "123456");

        assertThat(read(get("/api/admin/dashboard"), token).path("code").asInt()).isEqualTo(200);
        assertThat(read(get("/api/admin/shops?keyword=麦香&status=1"), token)
                .path("data").path("total").asInt()).isGreaterThan(0);
        assertThat(read(get("/api/admin/products?keyword=大米&status=1"), token)
                .path("data").path("total").asInt()).isGreaterThan(0);
        assertThat(read(get("/api/admin/users?keyword=buyer&role=BUYER"), token)
                .path("data").path("records").size()).isGreaterThan(0);
        assertThat(read(get("/api/admin/orders?status=3&keyword=XW2026"), token)
                .path("data").path("total").asInt()).isGreaterThan(0);
        assertThat(read(get("/api/admin/orders/1"), token).path("data").path("id").asLong()).isEqualTo(1L);
        assertThat(read(get("/api/admin/categories"), token).path("data").size()).isGreaterThan(0);
        assertThat(read(get("/api/admin/banners"), token).path("data").size()).isGreaterThan(0);

        JsonNode shopAudit = write(post("/api/admin/shops/3/audit"), token,
                "{\"pass\":true,\"reason\":\"资料完整\"}");
        assertThat(shopAudit.path("code").asInt()).isEqualTo(200);
        JsonNode productAudit = write(post("/api/admin/products/1/audit"), token,
                "{\"pass\":true,\"reason\":\"资料完整\"}");
        assertThat(productAudit.path("code").asInt()).isEqualTo(200);

        assertThat(write(put("/api/admin/users/7/status"), token, "{\"status\":0}")
                .path("code").asInt()).isEqualTo(200);
        assertThat(write(put("/api/admin/users/7/status"), token, "{\"status\":1}")
                .path("code").asInt()).isEqualTo(200);

        JsonNode category = write(post("/api/admin/categories"), token,
                "{\"parentId\":0,\"name\":\"测试分类\",\"icon\":\"Food\",\"sort\":99,\"status\":1}");
        long categoryId = category.path("data").path("id").asLong();
        assertThat(write(put("/api/admin/categories/" + categoryId), token,
                "{\"parentId\":0,\"name\":\"测试分类已更新\",\"icon\":\"Food\",\"sort\":99,\"status\":1}")
                .path("code").asInt()).isEqualTo(200);
        assertThat(write(delete("/api/admin/categories/" + categoryId), token, null)
                .path("code").asInt()).isEqualTo(200);

        JsonNode banner = write(post("/api/admin/banners"), token,
                "{\"title\":\"测试轮播\",\"subtitle\":\"流程测试\",\"image\":\"/images/products/rice.jpg\",\"link\":\"/products/1\",\"sort\":99,\"status\":1}");
        long bannerId = banner.path("data").path("id").asLong();
        assertThat(write(put("/api/admin/banners/" + bannerId), token,
                "{\"title\":\"测试轮播已更新\",\"subtitle\":\"流程测试\",\"image\":\"/images/products/rice.jpg\",\"link\":\"/products/1\",\"sort\":99,\"status\":1}")
                .path("code").asInt()).isEqualTo(200);
        assertThat(write(delete("/api/admin/banners/" + bannerId), token, null)
                .path("code").asInt()).isEqualTo(200);
        assertThat(read(get("/api/admin/audits"), token).path("data").path("total").asInt())
                .isGreaterThan(0);
    }

    @Test
    @Order(2)
    void merchantCanMaintainProductsAndShipOrders() throws Exception {
        String token = login("merchant", "123456");

        assertThat(read(get("/api/merchant/shop"), token).path("data").path("id").asLong()).isEqualTo(1L);
        assertThat(write(put("/api/merchant/shop"), token,
                "{\"name\":\"豫北麦香坊\",\"description\":\"更新后的店铺简介\",\"province\":\"河南省\",\"city\":\"新乡市\",\"address\":\"原阳县粮食产业园 6 号\",\"contactName\":\"陈守田\",\"contactPhone\":\"13800000002\",\"licenseNo\":\"91410725MA3X0001\"}")
                .path("code").asInt()).isEqualTo(200);
        assertThat(read(get("/api/merchant/dashboard"), token).path("data").path("productCount").asInt())
                .isGreaterThan(0);
        assertThat(read(get("/api/merchant/products?keyword=米&status=1"), token)
                .path("data").path("total").asInt()).isGreaterThan(0);
        assertThat(read(get("/api/merchant/categories"), token).path("data").size()).isGreaterThan(0);
        assertThat(read(get("/api/merchant/orders?status=3"), token)
                .path("data").path("total").asInt()).isGreaterThan(0);
        assertThat(read(get("/api/merchant/orders/1"), token).path("data").path("id").asLong())
                .isEqualTo(1L);

        JsonNode created = write(post("/api/merchant/products"), token,
                "{\"categoryId\":1,\"name\":\"流程测试商品\",\"subtitle\":\"自动化接口测试\",\"mainImage\":\"/images/products/rice.jpg\",\"detailImages\":\"/images/products/rice.jpg\",\"price\":12.80,\"originalPrice\":15.80,\"stock\":30,\"unit\":\"袋\",\"origin\":\"河南省\",\"spec\":\"500g\",\"description\":\"用于验证商家商品维护流程\",\"isHot\":0,\"isNew\":1}");
        long productId = created.path("data").path("id").asLong();
        assertThat(productId).isPositive();
        assertThat(write(put("/api/merchant/products/" + productId), token,
                "{\"categoryId\":1,\"name\":\"流程测试商品已更新\",\"subtitle\":\"自动化接口测试\",\"mainImage\":\"/images/products/rice.jpg\",\"detailImages\":\"/images/products/rice.jpg\",\"price\":13.80,\"originalPrice\":15.80,\"stock\":30,\"unit\":\"袋\",\"origin\":\"河南省\",\"spec\":\"500g\",\"description\":\"用于验证商家商品维护流程\",\"isHot\":0,\"isNew\":1}")
                .path("code").asInt()).isEqualTo(200);
        assertThat(write(put("/api/merchant/products/" + productId + "/status"), token,
                "{\"status\":0}").path("code").asInt()).isEqualTo(200);
        assertThat(write(delete("/api/merchant/products/" + productId), token, null)
                .path("code").asInt()).isEqualTo(200);

        assertThat(write(post("/api/merchant/orders/3/ship"), token,
                "{\"company\":\"顺丰速运\",\"trackingNo\":\"SF20261208001\"}")
                .path("code").asInt()).isEqualTo(200);
        assertThat(read(get("/api/merchant/orders/3"), token).path("data").path("status").asInt())
                .isEqualTo(2);
    }

    @Test
    @Order(3)
    void buyerCanUsePersonalTradeFeatures() throws Exception {
        String token = login("buyer", "123456");

        assertThat(read(get("/api/auth/me"), token).path("data").path("username").asText())
                .isEqualTo("buyer");
        assertThat(write(put("/api/auth/profile"), token,
                "{\"realName\":\"林小满\",\"nickname\":\"小满\",\"phone\":\"13800000003\",\"email\":\"lin@example.com\",\"avatar\":\"/images/avatar/u1.svg\"}")
                .path("code").asInt()).isEqualTo(200);
        assertThat(write(post("/api/auth/logout"), token, null).path("code").asInt()).isEqualTo(200);

        JsonNode address = write(post("/api/address"), token,
                "{\"receiverName\":\"林小满\",\"phone\":\"13800000003\",\"province\":\"河南省\",\"city\":\"郑州市\",\"district\":\"金水区\",\"detail\":\"测试路 1 号\",\"isDefault\":0}");
        long addressId = address.path("data").path("id").asLong();
        assertThat(read(get("/api/address"), token).path("data").size()).isGreaterThan(0);
        assertThat(write(put("/api/address/" + addressId), token,
                "{\"receiverName\":\"林小满\",\"phone\":\"13800000003\",\"province\":\"河南省\",\"city\":\"郑州市\",\"district\":\"金水区\",\"detail\":\"测试路 2 号\",\"isDefault\":0}")
                .path("code").asInt()).isEqualTo(200);
        assertThat(write(delete("/api/address/" + addressId), token, null).path("code").asInt())
                .isEqualTo(200);

        assertThat(read(get("/api/favorites"), token).path("data").size()).isGreaterThan(0);
        assertThat(write(post("/api/favorites/2"), token, null).path("code").asInt()).isEqualTo(200);
        assertThat(write(delete("/api/favorites/2"), token, null).path("code").asInt()).isEqualTo(200);

        assertThat(write(post("/api/cart"), token, "{\"productId\":2,\"quantity\":1}")
                .path("code").asInt()).isEqualTo(200);
        JsonNode cart = read(get("/api/cart"), token);
        long cartItemId = findCartItem(cart.path("data"), 2L);
        assertThat(write(put("/api/cart/" + cartItemId), token,
                "{\"quantity\":2,\"checked\":1}").path("code").asInt()).isEqualTo(200);
        assertThat(write(delete("/api/cart/" + cartItemId), token, null).path("code").asInt())
                .isEqualTo(200);
        assertThat(write(delete("/api/cart"), token, null).path("code").asInt()).isEqualTo(200);

        assertThat(read(get("/api/orders?status=3"), token)
                .path("data").path("records").size()).isGreaterThan(0);
        JsonNode created = write(post("/api/orders"), token,
                "{\"addressId\":1,\"fromCart\":false,\"remark\":\"自动化测试订单\",\"items\":[{\"productId\":2,\"quantity\":1}]}");
        long orderId = created.path("data").get(0).asLong();
        assertThat(read(get("/api/orders/" + orderId), token).path("data").path("status").asInt())
                .isZero();
        assertThat(write(post("/api/orders/" + orderId + "/cancel"), token, null)
                .path("code").asInt()).isEqualTo(200);

        JsonNode paidOrder = write(post("/api/orders"), token,
                "{\"addressId\":1,\"fromCart\":false,\"remark\":\"评价与退款测试\",\"items\":[{\"productId\":2,\"quantity\":1}]}");
        long paidOrderId = paidOrder.path("data").get(0).asLong();
        assertThat(write(post("/api/orders/" + paidOrderId + "/pay"), token, null)
                .path("code").asInt()).isEqualTo(200);

        String merchantToken = login("merchant", "123456");
        assertThat(write(post("/api/merchant/orders/" + paidOrderId + "/ship"), merchantToken,
                "{\"company\":\"中通快递\",\"trackingNo\":\"ZT20261208002\"}")
                .path("code").asInt()).isEqualTo(200);
        assertThat(write(post("/api/orders/" + paidOrderId + "/confirm"), token, null)
                .path("code").asInt()).isEqualTo(200);
        assertThat(write(post("/api/reviews"), token,
                "{\"orderId\":" + paidOrderId + ",\"productId\":2,\"rating\":5,\"content\":\"自动化流程评价\"}")
                .path("code").asInt()).isEqualTo(200);
        assertThat(read(get("/api/reviews/my"), token)
                .path("data").path("total").asInt()).isGreaterThan(0);
        assertThat(write(post("/api/orders/" + paidOrderId + "/refund"), token, null)
                .path("code").asInt()).isEqualTo(200);
        assertThat(write(post("/api/merchant/orders/" + paidOrderId + "/refund/approve"), merchantToken, null)
                .path("code").asInt()).isEqualTo(200);
        assertThat(read(get("/api/orders/" + paidOrderId), token)
                .path("data").path("status").asInt()).isEqualTo(6);

        String buyer3Token = login("buyer3", "123456");
        assertThat(write(put("/api/auth/password"), buyer3Token,
                "{\"oldPassword\":\"123456\",\"newPassword\":\"abc12345\"}")
                .path("code").asInt()).isEqualTo(200);
        assertThat(login("buyer3", "abc12345")).isNotBlank();
    }

    private long findCartItem(JsonNode items, long productId) {
        for (JsonNode item : items) {
            if (item.path("productId").asLong() == productId) {
                return item.path("id").asLong();
            }
        }
        throw new AssertionError("购物车中未找到商品 " + productId);
    }

    private String login(String username, String password) throws Exception {
        JsonNode body = write(post("/api/auth/login"), null,
                "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}");
        assertThat(body.path("code").asInt()).isEqualTo(200);
        return body.path("data").path("token").asText();
    }

    private JsonNode read(MockHttpServletRequestBuilder request, String token) throws Exception {
        return perform(request, token, null, null);
    }

    private JsonNode write(MockHttpServletRequestBuilder request, String token, String json) throws Exception {
        return perform(request, token, json, MediaType.APPLICATION_JSON);
    }

    private JsonNode perform(MockHttpServletRequestBuilder request, String token, String json,
                             MediaType contentType) throws Exception {
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        if (json != null) {
            request.contentType(contentType).content(json);
        }
        String content = mockMvc.perform(request).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        return objectMapper.readTree(content);
    }
}
