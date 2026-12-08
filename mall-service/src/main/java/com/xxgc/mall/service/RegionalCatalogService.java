package com.xxgc.mall.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xxgc.mall.common.BizException;
import com.xxgc.mall.common.ResultCode;
import com.xxgc.mall.domain.regional.ProvinceCatalog;
import com.xxgc.mall.domain.regional.ProvinceSummary;
import com.xxgc.mall.domain.regional.SpecialtyResult;
import com.xxgc.mall.domain.regional.SpecialtyView;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 读取本地省级风物目录并提供筛选能力。
 *
 * @author 秦建业
 */
@Service
public class RegionalCatalogService {

    private static final String DEFAULT_PROVINCE = "河南";
    private static final String CATALOG_PATH = "regional/provinces.json";

    private final List<ProvinceCatalog> catalogs;

    public RegionalCatalogService(ObjectMapper objectMapper) throws IOException {
        try (InputStream inputStream = new ClassPathResource(CATALOG_PATH).getInputStream()) {
            List<ProvinceCatalog> loaded = Arrays.asList(
                    objectMapper.readValue(inputStream, ProvinceCatalog[].class));
            this.catalogs = Collections.unmodifiableList(loaded);
        }
    }

    public List<ProvinceSummary> provinces() {
        return catalogs.stream().map(this::toSummary).collect(Collectors.toList());
    }

    public SpecialtyResult specialties(String provinceName) {
        ProvinceCatalog catalog = resolve(provinceName);
        List<SpecialtyView> views = new ArrayList<>();
        for (int i = 0; i < catalog.getSpecialties().size(); i++) {
            ProvinceCatalog.Specialty item = catalog.getSpecialties().get(i);
            SpecialtyView view = new SpecialtyView();
            view.setId(catalog.getAdcode() + "-" + String.format("%02d", i + 1));
            view.setName(item.getName());
            view.setPlace(item.getPlace());
            view.setCategory(item.getCategory());
            view.setReason(item.getReason());
            view.setTags(item.getTags());
            views.add(view);
        }
        SpecialtyResult result = new SpecialtyResult();
        result.setProvince(toSummary(catalog));
        result.setTotal(views.size());
        result.setSpecialties(views);
        return result;
    }

    public ProvinceCatalog resolve(String provinceName) {
        if (!StringUtils.hasText(provinceName)) {
            return findByName(DEFAULT_PROVINCE);
        }
        String input = provinceName.trim();
        for (ProvinceCatalog catalog : catalogs) {
            if (input.equals(catalog.getName()) || input.startsWith(catalog.getName())) {
                return catalog;
            }
        }
        throw new BizException(ResultCode.NOT_FOUND.getCode(), "暂未收录该省份的风物目录");
    }

    public List<ProvinceCatalog> allCatalogs() {
        return catalogs;
    }

    private ProvinceCatalog findByName(String name) {
        return catalogs.stream()
                .filter(item -> name.equals(item.getName()))
                .findFirst()
                .orElseThrow(() -> new BizException(ResultCode.NOT_FOUND));
    }

    private ProvinceSummary toSummary(ProvinceCatalog catalog) {
        ProvinceSummary summary = new ProvinceSummary();
        summary.setName(catalog.getName());
        summary.setShortName(catalog.getShortName());
        summary.setAdcode(catalog.getAdcode());
        summary.setRegion(catalog.getRegion());
        summary.setTagline(catalog.getTagline());
        summary.setDescription(catalog.getDescription());
        summary.setSpecialtyCount(catalog.getSpecialties().size());
        return summary;
    }
}
