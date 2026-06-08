package com.ccc.repository.impl;

import com.ccc.pojo.User;
import com.ccc.repository.UserRepositoryCustom;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Map;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
public class UserRepositoryImpl implements UserRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    private final BCryptPasswordEncoder passwordEncoder;

    public UserRepositoryImpl(BCryptPasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<User> getUsers(Map<String, String> params) {
        TypedQuery<User> query = entityManager.createQuery("SELECT u FROM User u ORDER BY u.id DESC", User.class);

        if (params != null) {
            int page = Math.max(1, Integer.parseInt(params.getOrDefault("page", "1")));
            int pageSize = Math.max(1, Integer.parseInt(params.getOrDefault("pageSize", "10")));
            query.setFirstResult((page - 1) * pageSize);
            query.setMaxResults(pageSize);
        }

        return query.getResultList();
    }

    @Override
    public boolean authenticate(String username, String password) {
        List<User> users = entityManager
                .createQuery("SELECT u FROM User u WHERE u.username = :username", User.class)
                .setParameter("username", username)
                .setMaxResults(1)
                .getResultList();

        return !users.isEmpty() && passwordEncoder.matches(password, users.get(0).getPassword());
    }
}
