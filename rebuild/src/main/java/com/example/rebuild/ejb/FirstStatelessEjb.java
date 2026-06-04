package com.example.rebuild.ejb;


import com.example.rebuild.ejb.model.User;
import com.example.rebuild.ejbClient.FirstStatelessEjbRemote;
import jakarta.ejb.LocalBean;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.stream.Collectors;

@Stateless
@LocalBean
public class FirstStatelessEjb implements FirstStatelessEjbRemote {
    @PersistenceContext
    private EntityManager entityManager;
    public FirstStatelessEjb() {
    }

    @Override
    public void insert(String name, String password) {
        entityManager.persist(new User(name, password));
    }

    @Override
    public List<UserDTO> getAllUsers() {
        List<User> users = entityManager.createNamedQuery("User.findAll", User.class).getResultList();
        return users.stream()
                .map(user -> new UserDTO(user.getUserId(), user.getUserName(), user.getUserPassword()))
                .collect(Collectors.toList());
    }

    @Override
    public UserDTO getUserByUsername(String userName, String password) {
        User userEntity = entityManager.createNamedQuery("User.findByUsernameAndPassword", User.class)
                .setParameter("userName", userName)
                .setParameter("userPassword", password)
                .getSingleResult();
        // Map User entity to UserDTO
        return new UserDTO(userEntity.getUserId(), userEntity.getUserName(),
                userEntity.getUserPassword());
    }

    @Override
    public UserDTO findByUsername(String username) {
        try {
            return entityManager.createQuery("SELECT new com.example.rebuild.ejb.UserDTO(u.userId, u.userName, u.userPassword) " +
                            "FROM User u WHERE u.userName = :uname", UserDTO.class)
                    .setParameter("uname", username)
                    .getSingleResult();
        } catch (jakarta.persistence.NoResultException e) {
            return null; // not found
        }
    }

    @Override
    public void deleteUser(int userId) {
        User u = entityManager.find(User.class, userId);
        if (u != null) {
            entityManager.remove(u);
        }
    }



}
