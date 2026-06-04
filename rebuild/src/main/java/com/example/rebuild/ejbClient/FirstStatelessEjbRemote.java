package com.example.rebuild.ejbClient;

import com.example.rebuild.ejb.UserDTO;
import com.example.rebuild.ejb.model.User;
import jakarta.ejb.Remote;

import java.util.List;

@Remote
public interface FirstStatelessEjbRemote {

    void insert(String name, String password);

    List<UserDTO> getAllUsers();
    UserDTO getUserByUsername(String userName,String password);
    UserDTO findByUsername(String username);
    void deleteUser(int userId);
}
