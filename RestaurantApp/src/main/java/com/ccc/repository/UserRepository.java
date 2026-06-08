/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ccc.repository;

import java.util.List;
import java.util.Map;

import com.ccc.pojo.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 *
 * @author Admin
 */
public interface UserRepository extends JpaRepository<User, Integer>, UserRepositoryCustom {

    @Query("SELECT u FROM User u WHERE u.username = :username")
    User findByUsername(@Param("username") String username);

    boolean existsByUsername(String username);

    default User getUserByUsername(String username) {
        return findByUsername(username);
    }

    default User addUser(User u) {
        return save(u);
    }

    default List<User> getUsers() {
        return findAll();
    }

    List<User> getUsers(Map<String, String> params);

    default long countUsers(Map<String, String> params) {
        return count();
    }

    default User getUserById(int userId) {
        return findById(userId).orElse(null);
    }

    boolean authenticate(String username, String password);

    default void deleteUser(int id) {
        deleteById(id);
    }

    default void updateUser(User u) {
        save(u);
    }
}
