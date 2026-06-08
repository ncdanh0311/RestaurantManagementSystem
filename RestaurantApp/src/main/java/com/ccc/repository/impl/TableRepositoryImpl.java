package com.ccc.repository.impl;

import com.ccc.pojo.RestaurantTable;
import com.ccc.repository.TableRepositoryCustom;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
public class TableRepositoryImpl implements TableRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Value("${tables.page-size:12}")
    private int pageSize;

    @Override
    public List<RestaurantTable> getTables(Map<String, String> params) {
        CriteriaBuilder b = entityManager.getCriteriaBuilder();
        CriteriaQuery<RestaurantTable> q = b.createQuery(RestaurantTable.class);
        Root<RestaurantTable> root = q.from(RestaurantTable.class);

        List<Predicate> predicates = buildPredicates(params, b, root);
        q.select(root).where(predicates.toArray(Predicate[]::new)).orderBy(b.asc(root.get("tableNumber")));

        TypedQuery<RestaurantTable> query = entityManager.createQuery(q);
        applyPagination(query, params);
        return query.getResultList();
    }

    @Override
    public long countTables(Map<String, String> params) {
        CriteriaBuilder b = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> q = b.createQuery(Long.class);
        Root<RestaurantTable> root = q.from(RestaurantTable.class);

        List<Predicate> predicates = buildPredicates(params, b, root);
        q.select(b.count(root)).where(predicates.toArray(Predicate[]::new));
        return entityManager.createQuery(q).getSingleResult();
    }

    private List<Predicate> buildPredicates(Map<String, String> params, CriteriaBuilder b, Root<RestaurantTable> root) {
        List<Predicate> predicates = new ArrayList<>();
        if (params == null) {
            return predicates;
        }

        String capacity = params.get("capacity");
        if (capacity != null && !capacity.isBlank()) {
            predicates.add(b.greaterThanOrEqualTo(root.get("capacity"), Integer.parseInt(capacity)));
        }

        String active = params.get("active");
        if (active != null && !active.isBlank()) {
            predicates.add(b.equal(root.get("active"), Boolean.parseBoolean(active)));
        }

        return predicates;
    }

    private void applyPagination(TypedQuery<?> query, Map<String, String> params) {
        if (params == null || !params.containsKey("page")) {
            return;
        }

        int page = Math.max(1, Integer.parseInt(params.getOrDefault("page", "1")));
        query.setFirstResult((page - 1) * pageSize);
        query.setMaxResults(pageSize);
    }
}
