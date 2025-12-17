package com.example.courseprifsapi.repos;

import com.example.courseprifsapi.model.Driver;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DriverRepository extends JpaRepository<Driver, Integer> {
}
