package org.webback.service;

import org.springframework.stereotype.Service;
import org.webback.entity.Book;
import org.webback.entity.Review;
import org.webback.entity.User;
import org.webback.repository.ReviewRepository;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    public Map<String, Object> getReviewsAndAverage(Long bookId) {
        List<Review> reviews = reviewRepository.findByBookId(bookId);
        Double average = reviewRepository.findAverageRatingByBookId(bookId);
        average = average != null ? average : 0.0;

        return Map.of(
                "code", 200,
                "averageRating", average,
                "reviews", reviews
        );
    }

    public Map<String, Object> addReview(Map<String, Object> payload) {
        try {
            Long userId = Long.valueOf(payload.get("userId").toString());
            Long bookId = Long.valueOf(payload.get("bookId").toString());
            Integer rating = Integer.parseInt(payload.get("rating").toString());
            String comment = payload.get("comment").toString();

            Review review = new Review();
            review.setUser(new User(userId));
            review.setBook(new Book(bookId));
            review.setRating(rating);
            review.setComment(comment);
            review.setCreatedAt(LocalDateTime.now());

            Review saved = reviewRepository.save(review);
            return Map.of("code", 200, "message", "评论添加成功", "review", saved);

        } catch (Exception e) {
            return Map.of("code", 400, "message", "添加评论失败：" + e.getMessage());
        }
    }
}
