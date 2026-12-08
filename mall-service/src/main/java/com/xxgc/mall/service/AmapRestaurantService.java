package com.xxgc.mall.service;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.xxgc.mall.domain.regional.ProvinceCatalog;
import com.xxgc.mall.domain.regional.RestaurantInfo;
import com.xxgc.mall.domain.regional.RestaurantResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.PreDestroy;
import java.net.URLEncoder;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * 通过高德 Web 服务检索省级餐饮地点。密钥只在后端使用。
 *
 * @author 秦建业
 */
@Service
public class AmapRestaurantService {

    private static final Logger log = LoggerFactory.getLogger(AmapRestaurantService.class);
    private static final String AMAP_SEARCH_URL = "https://restapi.amap.com/v3/place/text";
    private static final String RESTAURANT_TYPE = "050000";
    private static final String LOCATION_SEPARATOR = ",";
    private static final String EMPTY_ARRAY = "[]";
    private static final int MIN_LOCATION_PARTS = 2;
    private static final int PAGE_SIZE = 25;
    private static final int DISPLAY_SIZE = 20;
    private static final int MAX_PAGES = 3;
    private static final long CACHE_TTL_MS = 10 * 60 * 1000L;
    private static final String AMAP_PHOTO_PROCESS =
            "image/resize,m_fill,w_640,h_420/quality,q_76/format,webp";
    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Map<String, CachedRestaurants> cache = new ConcurrentHashMap<>();
    private final Map<String, CompletableFuture<RestaurantResult>> inFlight =
            new ConcurrentHashMap<>();
    private final ExecutorService refreshExecutor = Executors.newFixedThreadPool(2, task -> {
        Thread thread = new Thread(task, "amap-restaurant-refresh");
        thread.setDaemon(true);
        return thread;
    });

    @Value("${mall.amap.key:}")
    private String amapKey;

    @Value("${mall.amap.timeout-seconds:10}")
    private int timeoutSeconds;

    /**
     * 返回仍在有效期内的餐厅缓存，供智能助手首字路径直接使用。
     */
    public RestaurantResult cached(ProvinceCatalog province) {
        CachedRestaurants cached = cache.get(province.getName());
        if (cached == null
                || System.currentTimeMillis() - cached.createdAt >= CACHE_TTL_MS) {
            return null;
        }
        return cached.result;
    }

    /**
     * 同一省份只发起一次后台查询，避免连续提问重复访问高德。
     */
    public CompletableFuture<RestaurantResult> searchAsync(ProvinceCatalog province) {
        RestaurantResult cached = cached(province);
        if (cached != null) {
            return CompletableFuture.completedFuture(cached);
        }
        CompletableFuture<RestaurantResult> query = new CompletableFuture<>();
        CompletableFuture<RestaurantResult> running =
                inFlight.putIfAbsent(province.getName(), query);
        if (running != null) {
            return running;
        }
        try {
            refreshExecutor.execute(() -> {
                try {
                    query.complete(search(province));
                } catch (Exception exception) {
                    query.complete(unavailable(province, "unavailable",
                            "地图服务暂时不可用，请稍后重试"));
                } finally {
                    inFlight.remove(province.getName(), query);
                }
            });
        } catch (RuntimeException exception) {
            inFlight.remove(province.getName(), query);
            query.complete(unavailable(province, "unavailable",
                    "地图服务暂时不可用，请稍后重试"));
        }
        return query;
    }

    /**
     * 查询尚未完成时返回明确状态，避免智能助手谎称没有餐厅。
     */
    public RestaurantResult loading(ProvinceCatalog province) {
        return unavailable(province, "loading", "餐厅数据正在同步，稍后刷新即可看到在地好店");
    }

    public RestaurantResult search(ProvinceCatalog province) {
        if (!StringUtils.hasText(amapKey)) {
            return unavailable(province, "not_configured", "地图服务尚未配置，特产地目录仍可正常浏览");
        }
        CachedRestaurants cached = cache.get(province.getName());
        if (cached != null && System.currentTimeMillis() - cached.createdAt < CACHE_TTL_MS) {
            return cached.result;
        }
        try {
            List<RestaurantInfo> restaurants = new ArrayList<>();
            Set<String> seen = new HashSet<>();
            for (int page = 1; page <= MAX_PAGES && restaurants.size() < DISPLAY_SIZE; page++) {
                Map<String, Object> params = new LinkedHashMap<>();
                params.put("key", amapKey);
                params.put("keywords", province.getName() + "特色美食");
                params.put("city", province.getAdcode());
                params.put("citylimit", "true");
                params.put("types", RESTAURANT_TYPE);
                params.put("offset", String.valueOf(PAGE_SIZE));
                params.put("page", String.valueOf(page));
                params.put("extensions", "all");
                String body = HttpUtil.get(AMAP_SEARCH_URL, params, timeoutSeconds * 1000);
                JSONObject response = JSONUtil.parseObj(body);
                if (!"1".equals(response.getStr("status"))) {
                    log.warn("高德餐饮检索失败，info={}", response.getStr("info"));
                    return unavailable(province, "upstream_error", "地图服务暂时没有返回餐厅，请稍后重试");
                }
                JSONArray pois = response.getJSONArray("pois");
                int previousSize = restaurants.size();
                mapRestaurants(pois, restaurants, seen);
                if (pois == null || pois.size() < PAGE_SIZE || restaurants.size() == previousSize) {
                    break;
                }
            }
            if (restaurants.isEmpty()) {
                return unavailable(province, "no_result", "高德地图暂未检索到本省餐厅，请稍后刷新");
            }
            RestaurantResult result = available(province, restaurants);
            cache.put(province.getName(), new CachedRestaurants(result, System.currentTimeMillis()));
            return result;
        } catch (Exception exception) {
            log.warn("高德餐饮检索异常，province={}，reason={}", province.getName(),
                    exception.getClass().getSimpleName());
            return unavailable(province, "unavailable", "地图服务暂时不可用，请稍后重试");
        }
    }

    private void mapRestaurants(JSONArray pois, List<RestaurantInfo> restaurants, Set<String> seen) {
        if (pois == null || pois.isEmpty()) {
            return;
        }
        for (int i = 0; i < pois.size() && restaurants.size() < DISPLAY_SIZE; i++) {
            JSONObject poi = pois.getJSONObject(i);
            String name = clean(poi.getStr("name"));
            String id = clean(poi.getStr("id"));
            if (!StringUtils.hasText(name) || !seen.add(id + "|" + name)) {
                continue;
            }
            JSONObject business = poi.getJSONObject("biz_ext");
            RestaurantInfo item = new RestaurantInfo();
            item.setId(id);
            item.setName(name);
            item.setType(clean(poi.getStr("type")));
            item.setAddress(clean(poi.getStr("address")));
            item.setTelephone(clean(poi.getStr("tel")));
            item.setProvince(clean(poi.getStr("pname")));
            item.setCity(clean(poi.getStr("cityname")));
            item.setDistrict(clean(poi.getStr("adname")));
            item.setRating(business == null ? "" : clean(business.getStr("rating")));
            item.setCost(business == null ? "" : clean(business.getStr("cost")));
            item.setOpenTime(business == null ? "" : firstText(business.getStr("opentime2"),
                    business.getStr("open_time")));
            item.setTags(splitTags(poi.getStr("tag")));
            applyLocation(item, clean(poi.getStr("location")));
            applyPhoto(item, poi.getJSONArray("photos"));
            restaurants.add(item);
        }
    }

    private void applyLocation(RestaurantInfo item, String location) {
        if (!StringUtils.hasText(location) || !location.contains(LOCATION_SEPARATOR)) {
            return;
        }
        String[] parts = location.split(LOCATION_SEPARATOR);
        if (parts.length < MIN_LOCATION_PARTS) {
            return;
        }
        item.setLongitude(parts[0].trim());
        item.setLatitude(parts[1].trim());
        String mapName;
        try {
            mapName = URLEncoder.encode(item.getName(), StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException exception) {
            mapName = item.getName();
        }
        item.setMapUrl("https://uri.amap.com/marker?position=" + location
                + "&name=" + mapName + "&src=xiangweiji&coordinate=gaode&callnative=1");
    }

    private void applyPhoto(RestaurantInfo item, JSONArray photos) {
        if (photos == null || photos.isEmpty()) {
            return;
        }
        String url = photos.getJSONObject(0).getStr("url");
        if (StringUtils.hasText(url)) {
            item.setPhotoUrl(optimizePhotoUrl(url));
        }
    }

    private String optimizePhotoUrl(String url) {
        String secureUrl = url.replaceFirst("^http://", "https://").trim();
        String lowerUrl = secureUrl.toLowerCase(Locale.ROOT);
        boolean amapPhotoHost = lowerUrl.startsWith("https://aos-comment.amap.com/")
                || lowerUrl.startsWith("https://store.is.autonavi.com/");
        if (!amapPhotoHost) {
            return secureUrl;
        }
        String separator = secureUrl.contains("?") ? "&" : "?";
        return secureUrl + separator + "x-oss-process=" + AMAP_PHOTO_PROCESS;
    }

    private List<String> splitTags(String value) {
        if (!StringUtils.hasText(value)) {
            return Collections.emptyList();
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .limit(5)
                .collect(Collectors.toList());
    }

    private String firstText(String first, String second) {
        return StringUtils.hasText(first) ? first : clean(second);
    }

    private String clean(String value) {
        if (!StringUtils.hasText(value) || EMPTY_ARRAY.equals(value.trim())) {
            return "";
        }
        return value.trim();
    }

    private RestaurantResult available(ProvinceCatalog province, List<RestaurantInfo> restaurants) {
        RestaurantResult result = baseResult(province, "ok", true, "已接入高德地图实时餐饮数据");
        result.setCount(restaurants.size());
        result.setRestaurants(restaurants);
        return result;
    }

    private RestaurantResult unavailable(ProvinceCatalog province, String status, String message) {
        RestaurantResult result = baseResult(province, status, false, message);
        result.setCount(0);
        result.setRestaurants(Collections.emptyList());
        return result;
    }

    private RestaurantResult baseResult(ProvinceCatalog province, String status, boolean available,
                                        String message) {
        RestaurantResult result = new RestaurantResult();
        result.setProvince(province.getName());
        result.setStatus(status);
        result.setAvailable(available);
        result.setMessage(message);
        result.setSource("高德地图");
        result.setUpdatedAt(LocalDateTime.now().format(TIME_FORMATTER));
        return result;
    }

    private static class CachedRestaurants {

        private final RestaurantResult result;
        private final long createdAt;

        CachedRestaurants(RestaurantResult result, long createdAt) {
            this.result = result;
            this.createdAt = createdAt;
        }
    }

    @PreDestroy
    public void shutdownRefreshExecutor() {
        refreshExecutor.shutdownNow();
    }
}
