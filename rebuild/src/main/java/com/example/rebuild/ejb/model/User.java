package com.example.rebuild.ejb.model;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "users")
@NamedQuery(name = "User.findAll", query = "SELECT u FROM User u")
@NamedQuery(name = "User.findByUsernameAndPassword", query = "SELECT u FROM User u WHERE u.userName = :userName AND u.userPassword = :userPassword")
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int userId;

    @Column(name = "userName")
    private String userName;

    @Column(name="userPassword")
    private String userPassword;

    public User(){

    }

    public User(String userName, String userPassword){this.userName = userName; this.userPassword = userPassword;}

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public int getUserId(){return userId;}

    public void setUserId(int userId){this.userId = userId;}

    public String getUserPassword() {
        return userPassword;
    }
    public void setUserPassword(String userPassword) {
        this.userPassword = userPassword;}


}
