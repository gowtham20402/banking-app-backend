package com.banking.service;

import com.banking.entity.Rating;
import com.banking.entity.User;
import com.banking.repository.RatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class RatingService {
    @Autowired
    private RatingRepository ratingRepository;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public Rating createOrUpdateRating(User user, Integer rating, String review) {
        Optional<Rating> existingRating = ratingRepository.findByUser(user);
        
        if (existingRating.isPresent()) {
            // Update existing rating
            Rating ratingEntity = existingRating.get();
            ratingEntity.setRating(rating);
            ratingEntity.setReview(review);
            return ratingRepository.save(ratingEntity);
        } else {
            // Create new rating
            Rating newRating = new Rating();
            newRating.setUser(user);
            newRating.setRating(rating);
            newRating.setReview(review);
            return ratingRepository.save(newRating);
        }
    }

    public Optional<Rating> getRatingByUser(User user) {
        return ratingRepository.findByUser(user);
    }

    public List<Rating> getAllRatings() {
        return ratingRepository.findAllByOrderByCreatedAtDesc();
    }
}

