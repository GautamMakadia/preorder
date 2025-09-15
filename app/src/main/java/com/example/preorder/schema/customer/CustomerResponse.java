package com.example.preorder.schema.customer;

import com.example.preorder.schema.user.UserDTO;

public class CustomerResponse {
    private Long id;
    private String name;
    private Long phone;
    private UserDTO user;

    // Default constructor
    public CustomerResponse() {}

    // Constructor with all fields
    public CustomerResponse(Long id, String name, Long phone, UserDTO user) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.user = user;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Long getPhone() {
        return phone;
    }

    public UserDTO getUser() {
        return user;
    }

    // Setters
    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPhone(Long phone) {
        this.phone = phone;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    @Override
    public String toString() {
        return "CustomerResponse{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", phone=" + phone +
                ", user=" + user +
                '}';
    }
}
