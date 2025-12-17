package com.example.courseprifsapi.model.dto;

import java.time.LocalDateTime;

public class UserDTO {
    private int id;
    private String login;
    private String name;
    private String surname;
    private String phoneNumber;
    private String address;
    private String userType; // "BasicUser", "Restaurant", "Driver"
    private LocalDateTime dateCreated;

    public UserDTO(int id, String login, String name, String surname,
                   String phoneNumber, String address, String userType,
                   LocalDateTime dateCreated) {
        this.id = id;
        this.login = login;
        this.name = name;
        this.surname = surname;
        this.phoneNumber = phoneNumber;
        this.address = address;
        this.userType = userType;
        this.dateCreated = dateCreated;
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }

    public LocalDateTime getDateCreated() { return dateCreated; }
    public void setDateCreated(LocalDateTime dateCreated) { this.dateCreated = dateCreated; }
}