package com.example.courseprifsapi.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/test")
    public String test() {
        return "REST API veikia!";
    }

    @GetMapping("/hello")
    public String hello() {
        return "Sveiki atvykę į CoursePrivs API!";
    }
    
    @GetMapping("/")
    public String home() {
        return "CoursePrivs REST API - Food Ordering System";
    }
}
