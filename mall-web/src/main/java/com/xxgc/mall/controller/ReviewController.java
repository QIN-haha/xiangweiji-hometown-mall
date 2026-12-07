package com.xxgc.mall.controller;

import com.xxgc.mall.common.PageResult;
import com.xxgc.mall.common.R;
import com.xxgc.mall.common.UserContext;
import com.xxgc.mall.domain.dto.ReviewDTO;
import com.xxgc.mall.domain.entity.Review;
import com.xxgc.mall.service.ReviewService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 评价接口。
 */
@Tag(name = "商品评价")
@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @Resource
    private ReviewService reviewService;

    @PostMapping
    public R<Void> create(@Valid @RequestBody ReviewDTO dto) {
        reviewService.create(UserContext.getUserId(), dto);
        return R.ok("评价已提交", null);
    }

    @GetMapping("/my")
    public R<PageResult<Review>> my(@RequestParam(defaultValue = "1") int pageNum,
                                    @RequestParam(defaultValue = "10") int pageSize) {
        return R.ok(reviewService.myReviews(UserContext.getUserId(), pageNum, pageSize));
    }
}
