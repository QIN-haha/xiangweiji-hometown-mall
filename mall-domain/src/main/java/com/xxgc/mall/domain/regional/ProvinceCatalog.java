package com.xxgc.mall.domain.regional;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

/**
 * 省级风物目录，数据来自随应用发布的本地精选内容。
 *
 * @author 秦建业
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProvinceCatalog {

    private String name;
    private String shortName;
    private String adcode;
    private String region;
    private String tagline;
    private String description;
    private List<Specialty> specialties;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Specialty {

        private String name;
        private String place;
        private String category;
        private String reason;
        private List<String> tags;
    }
}
