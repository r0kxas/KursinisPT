package com.example.courseprifsapi.repos;

import com.example.courseprifsapi.model.Chat;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatRepo extends JpaRepository<Chat, Integer> {
    Chat getChatByFoodOrder_Id(int id);
}
