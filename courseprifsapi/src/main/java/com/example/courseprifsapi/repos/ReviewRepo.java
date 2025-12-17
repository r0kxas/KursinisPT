package com.example.courseprifsapi.repos;

import com.example.courseprifsapi.model.Review;
import com.example.courseprifsapi.model.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepo extends JpaRepository<Review, Integer> {
    List<Review> findByChat(Chat chat);

    @Query("SELECT r FROM Review r WHERE r.chat.id = :chatId")
    List<Review> getReviewsByChat_Id(@Param("chatId") int chatId);
}