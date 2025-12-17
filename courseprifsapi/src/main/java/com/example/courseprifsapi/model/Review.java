package com.example.courseprifsapi.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    private int rating;
    private String reviewText;
    private LocalDate dateCreated;
    
    @ManyToOne
    private User commentOwner;
    
    @ManyToOne
    private User feedbackUser;
    
    @JsonIgnore
    @ManyToOne
    private Chat chat;

    public Review(String reviewText, User commentOwner, Chat chat) {
        this.reviewText = reviewText;
        this.commentOwner = commentOwner;
        this.chat = chat;
        this.dateCreated = LocalDate.now();
    }
}
