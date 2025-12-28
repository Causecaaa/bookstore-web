package org.webback.controller;

import org.springframework.web.bind.annotation.*;
import org.webback.entity.Review;
import org.webback.service.ReviewService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reviews")
@CrossOrigin
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // 获取某本书的评论及平均评分
    @GetMapping("/book/{bookId}")
    public Map<String, Object> getReviewsWithAverage(@PathVariable Long bookId) {
        return reviewService.getReviewsAndAverage(bookId);
    }

    // 添加评论
    @PostMapping
    public Map<String, Object> addReview(@RequestBody Map<String, Object> payload) {
        return reviewService.addReview(payload);
    }
}
