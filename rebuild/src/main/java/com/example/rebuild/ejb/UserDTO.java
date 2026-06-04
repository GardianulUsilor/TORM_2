package com.example.rebuild.ejb;

import java.io.Serializable;

public class UserDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private int userId;
    private String userName;
    private String userPassword;  // Added password field

    public UserDTO() {
    }

    public UserDTO(int userId, String userName, String userPassword) {
        this.userId = userId;
        this.userName = userName;
        this.userPassword = userPassword;  // Set password
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserPassword() {  // Getter for password
        return userPassword;
    }

    public void setUserPassword(String userPassword) {  // Setter for password
        this.userPassword = userPassword;
    }
}
