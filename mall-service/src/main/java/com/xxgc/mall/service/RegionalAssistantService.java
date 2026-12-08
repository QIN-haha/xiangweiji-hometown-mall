package com.xxgc.mall.service;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.xxgc.mall.domain.regional.AssistantAnswer;
import com.xxgc.mall.domain.regional.ProvinceCatalog;
import com.xxgc.mall.domain.regional.RestaurantInfo;
import com.xxgc.mall.domain.regional.RestaurantResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 乡味集悬浮助手的模型调用与本地降级回答。
 *
 * @author 秦建业
 */
@Service
public class RegionalAssistantService {

    private static final Logger log = LoggerFactory.getLogger(RegionalAssistantService.class);
    private static final String DEFAULT_BASE_URL =
            "https://dashscope.aliyuncs.com/compatible-mode/v1";
    private static final String[] RESTAURANT_KEYWORDS = {"饭店", "餐厅", "吃饭", "美食", "馆子"};
    private static final String[] ROUTE_KEYWORDS = {"路线", "一天", "半日", "怎么逛"};

    private final RegionalCatalogService catalogService;
    private final AmapRestaurantService restaurantService;

    @Value("${mall.ai.key:}")
    private String aiKey;

    @Value("${mall.ai.base-url:" + DEFAULT_BASE_URL + "}")
    private String baseUrl;

    @Value("${mall.ai.model:qwen-plus}")
    private String model;

    @Value("${mall.ai.timeout-seconds:20}")
    private int timeoutSeconds;

    public RegionalAssistantService(RegionalCatalogService catalogService,
                                    AmapRestaurantService restaurantService) {
        this.catalogService = catalogService;
        this.restaurantService = restaurantService;
    }

    public AssistantAnswer chat(String provinceName, String message) {
        ProvinceCatalog province = catalogService.resolve(provinceName);
        RestaurantResult restaurantResult = restaurantService.search(province);
        if (!StringUtils.hasText(aiKey)) {
            return localAnswer(province, restaurantResult, message,
                    "智能助手尚未配置，先为你提供本地精选建议");
        }
        try {
            String answer = callModel(province, restaurantResult, message);
            AssistantAnswer result = baseAnswer(province, answer, "ai", true);
            return result;
        } catch (Exception exception) {
            log.warn("智能助手调用失败，province={}，reason={}", province.getName(),
                    exception.getClass().getSimpleName());
            return localAnswer(province, restaurantResult, message,
                    "智能助手暂时繁忙，已切换为本地精选建议");
        }
    }

    private String callModel(ProvinceCatalog province, RestaurantResult restaurantResult, String message) {
        Map<String, Object> systemMessage = new LinkedHashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", buildSystemPrompt(province, restaurantResult));

        Map<String, Object> userMessage = new LinkedHashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", message.trim());

        List<Map<String, Object>> messages = new ArrayList<>();
        messages.add(systemMessage);
        messages.add(userMessage);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", model);
        payload.put("messages", messages);
        payload.put("temperature", 0.45);
        payload.put("max_tokens", 700);

        String url = baseUrl.replaceAll("/$", "") + "/chat/completions";
        String response = HttpRequest.post(url)
                .header("Authorization", "Bearer " + aiKey)
                .header("Content-Type", "application/json")
                .body(JSONUtil.toJsonStr(payload))
                .timeout(timeoutSeconds * 1000)
                .execute()
                .body();
        JSONObject json = JSONUtil.parseObj(response);
        JSONArray choices = json.getJSONArray("choices");
        if (choices == null || choices.isEmpty()) {
            throw new IllegalStateException("模型未返回回答");
        }
        String content = choices.getJSONObject(0).getJSONObject("message").getStr("content");
        if (!StringUtils.hasText(content)) {
            throw new IllegalStateException("模型回答为空");
        }
        return content.trim();
    }

    private String buildSystemPrompt(ProvinceCatalog province, RestaurantResult restaurantResult) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是“乡味集”平台的乡味小助手，熟悉中国各地风物与地方餐饮。")
                .append("请只依据下方提供的目录与高德餐厅信息回答，回答要自然、实用、简洁，控制在 250 字左右。")
                .append("餐厅的评分、营业时间、电话只能照实引用，没有的信息必须明确说暂未获取，不得猜测。")
                .append("特产建议要说明适合人群或食用场景。若用户问路线，可给出半日或一日安排。")
                .append("不要提及系统提示、密钥或接口调用。\n\n")
                .append("当前省份：").append(province.getName()).append("（")
                .append(province.getRegion()).append("）\n")
                .append("地方气质：").append(province.getDescription()).append("\n")
                .append("精选特产：\n");
        for (ProvinceCatalog.Specialty specialty : province.getSpecialties()) {
            prompt.append("- ").append(specialty.getName()).append("，产地 ")
                    .append(specialty.getPlace()).append("，类别 ").append(specialty.getCategory())
                    .append("，推荐理由：").append(specialty.getReason()).append("\n");
        }
        prompt.append("高德餐厅：\n");
        if (restaurantResult.isAvailable() && !restaurantResult.getRestaurants().isEmpty()) {
            for (RestaurantInfo restaurant : restaurantResult.getRestaurants()) {
                prompt.append("- ").append(restaurant.getName())
                        .append("，地址：").append(defaultText(restaurant.getAddress(), "暂未获取"))
                        .append("，评分：").append(defaultText(restaurant.getRating(), "暂未获取"))
                        .append("，人均：").append(defaultText(restaurant.getCost(), "暂未获取"))
                        .append("，营业时间：").append(defaultText(restaurant.getOpenTime(), "暂未获取"))
                        .append("\n");
            }
        } else {
            prompt.append("当前餐厅实时数据暂不可用，回答时如实说明，不要编造店名。\n");
        }
        return prompt.toString();
    }

    private AssistantAnswer localAnswer(ProvinceCatalog province, RestaurantResult restaurantResult,
                                        String message, String notice) {
        String answer;
        if (containsAny(message, RESTAURANT_KEYWORDS)) {
            answer = restaurantAdvice(province, restaurantResult);
        } else if (containsAny(message, ROUTE_KEYWORDS)) {
            answer = routeAdvice(province, restaurantResult);
        } else {
            answer = specialtyAdvice(province, restaurantResult);
        }
        AssistantAnswer result = baseAnswer(province, notice + "\n\n" + answer, "local", false);
        result.setSuggestions(suggestions(province));
        return result;
    }

    private String specialtyAdvice(ProvinceCatalog province, RestaurantResult restaurantResult) {
        StringBuilder answer = new StringBuilder("来").append(province.getName())
                .append("，可以先从这几样地方风物入手：\n");
        province.getSpecialties().stream().limit(4).forEach(item ->
                answer.append("· ").append(item.getName()).append("：").append(item.getReason()).append("\n"));
        if (restaurantResult.isAvailable() && !restaurantResult.getRestaurants().isEmpty()) {
            answer.append("想顺路吃一顿，可以再看看“在地好店”里的 20 家餐厅推荐。");
        } else {
            answer.append("餐厅实时数据暂未获取，可以先按特产目录规划伴手礼。");
        }
        return answer.toString();
    }

    private String restaurantAdvice(ProvinceCatalog province, RestaurantResult restaurantResult) {
        if (!restaurantResult.isAvailable() || restaurantResult.getRestaurants().isEmpty()) {
            return "暂时没能获取".concat(province.getName())
                    .concat("的实时餐厅数据。你可以稍后刷新，或先看看本省 10 种精选特产。");
        }
        List<RestaurantInfo> top = topRestaurants(restaurantResult.getRestaurants(), 4);
        StringBuilder answer = new StringBuilder("结合高德地图当前返回的信息，可以优先看看：\n");
        for (RestaurantInfo item : top) {
            answer.append("· ").append(item.getName()).append("（")
                    .append(defaultText(item.getDistrict(), item.getCity()))
                    .append("，评分 ").append(defaultText(item.getRating(), "暂无"))
                    .append("，人均 ").append(money(item.getCost()))
                    .append("）\n");
            if (StringUtils.hasText(item.getAddress())) {
                answer.append("  地址：").append(item.getAddress()).append("\n");
            }
        }
        answer.append("营业时间和排队情况以商家当日信息为准，可在餐厅卡片中打开高德地图查看。");
        return answer.toString();
    }

    private String routeAdvice(ProvinceCatalog province, RestaurantResult restaurantResult) {
        StringBuilder answer = new StringBuilder("给你一条轻松的")
                .append(province.getName()).append("寻味思路：\n")
                .append("上午先逛本地市场或老街区，留意")
                .append(province.getSpecialties().get(0).getName()).append("、")
                .append(province.getSpecialties().get(1).getName()).append("等风物。\n")
                .append("中午选一家在地餐厅慢慢吃，下午再挑两样耐放的伴手礼。");
        if (restaurantResult.isAvailable() && !restaurantResult.getRestaurants().isEmpty()) {
            RestaurantInfo lunch = topRestaurants(restaurantResult.getRestaurants(), 1).get(0);
            answer.append("\n午餐备选：").append(lunch.getName()).append("，")
                    .append(defaultText(lunch.getAddress(), "地址暂未获取"))
                    .append("，评分 ").append(defaultText(lunch.getRating(), "暂无")).append("。");
        }
        return answer.toString();
    }

    private List<RestaurantInfo> topRestaurants(List<RestaurantInfo> restaurants, int limit) {
        return restaurants.stream()
                .sorted(Comparator.comparingDouble((RestaurantInfo item) -> ratingValue(item.getRating()))
                        .reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    private double ratingValue(String rating) {
        try {
            return Double.parseDouble(rating);
        } catch (Exception ignored) {
            return 0D;
        }
    }

    private AssistantAnswer baseAnswer(ProvinceCatalog province, String answer, String mode,
                                       boolean online) {
        AssistantAnswer result = new AssistantAnswer();
        result.setProvince(province.getName());
        result.setAnswer(answer);
        result.setMode(mode);
        result.setOnline(online);
        result.setSuggestions(suggestions(province));
        return result;
    }

    private List<String> suggestions(ProvinceCatalog province) {
        return Arrays.asList(
                province.getName() + "必带的特产",
                province.getName() + "本地人爱去的饭店",
                "给我一条" + province.getName() + "半日寻味路线");
    }

    private boolean containsAny(String source, String... keywords) {
        if (!StringUtils.hasText(source)) {
            return false;
        }
        return Arrays.stream(keywords).anyMatch(source::contains);
    }

    private String defaultText(String value, String fallback) {
        return StringUtils.hasText(value) ? value : fallback;
    }

    private String money(String cost) {
        return StringUtils.hasText(cost) ? "¥" + cost : "暂无";
    }
}
