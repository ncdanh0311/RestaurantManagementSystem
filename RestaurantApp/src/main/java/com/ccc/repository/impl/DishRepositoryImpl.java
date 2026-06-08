package com.ccc.repository.impl;

import com.ccc.pojo.Dish;
import com.ccc.pojo.User;
import com.ccc.repository.DishRepositoryCustom;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class DishRepositoryImpl implements DishRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Value("${dishes.page-size:20}")
    private int pageSize;

    @Override
    public List<Dish> getDishs(Map<String, String> params) {
        CriteriaBuilder b = entityManager.getCriteriaBuilder();
        CriteriaQuery<Dish> q = b.createQuery(Dish.class);
        Root<Dish> root = q.from(Dish.class);
        root.fetch("categoryId", JoinType.LEFT);
        root.fetch("userId", JoinType.LEFT);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(b.isTrue(root.get("active")));
        appendDishFilters(params, b, root, predicates);

        q.select(root).where(predicates.toArray(Predicate[]::new)).orderBy(b.desc(root.get("id")));

        TypedQuery<Dish> query = entityManager.createQuery(q);
        applyPagination(query, params, pageSize);
        return query.getResultList();
    }

    @Override
    public List<Dish> getDishs(Map<String, String> params, User currentChef) {
        CriteriaBuilder b = entityManager.getCriteriaBuilder();
        CriteriaQuery<Dish> q = b.createQuery(Dish.class);
        Root<Dish> root = q.from(Dish.class);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(b.equal(root.get("userId").get("id"), currentChef.getId()));
        predicates.add(b.isTrue(root.get("active")));
        appendDishFilters(params, b, root, predicates);

        q.select(root).where(predicates.toArray(Predicate[]::new)).orderBy(b.desc(root.get("id")));

        TypedQuery<Dish> query = entityManager.createQuery(q);
        applyPagination(query, params, pageSize);
        return query.getResultList();
    }

    @Override
    public void transferDishes(int fromUserId, int toUserId) {
        Query query = entityManager.createQuery(
                "UPDATE Dish d SET d.userId.id = :toId WHERE d.userId.id = :fromId");
        query.setParameter("toId", toUserId);
        query.setParameter("fromId", fromUserId);
        query.executeUpdate();
    }

    private void appendDishFilters(Map<String, String> params, CriteriaBuilder b, Root<Dish> root,
            List<Predicate> predicates) {
        if (params == null) {
            return;
        }

        String kw = params.get("kw");
        if (kw != null && !kw.isBlank()) {
            predicates.add(b.like(b.lower(root.get("name")), "%" + kw.trim().toLowerCase() + "%"));
        }

        String categoryId = params.get("cateId");
        if (categoryId != null && !categoryId.isBlank()) {
            predicates.add(b.equal(root.get("categoryId").get("id"), Integer.parseInt(categoryId)));
        }
    }

    private void applyPagination(TypedQuery<?> query, Map<String, String> params, int size) {
        if (params == null || !params.containsKey("page")) {
            return;
        }

        int page = Math.max(1, Integer.parseInt(params.getOrDefault("page", "1")));
        query.setFirstResult((page - 1) * size);
        query.setMaxResults(size);
    }
}
