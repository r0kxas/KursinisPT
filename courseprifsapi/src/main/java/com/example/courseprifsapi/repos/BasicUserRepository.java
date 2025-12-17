package com.example.courseprifsapi.repos;

import com.example.courseprifsapi.model.BasicUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BasicUserRepository extends JpaRepository<BasicUser, Integer> {
}
