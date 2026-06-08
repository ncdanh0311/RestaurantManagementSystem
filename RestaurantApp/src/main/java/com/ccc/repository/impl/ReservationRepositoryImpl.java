package com.ccc.repository.impl;

import com.ccc.pojo.Reservation;
import com.ccc.repository.ReservationRepositoryCustom;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
public class ReservationRepositoryImpl implements ReservationRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Value("${reservations.page-size:6}")
    private int pageSize;

    @Override
    public List<Reservation> getReservations(Map<String, String> params) {
        CriteriaBuilder b = entityManager.getCriteriaBuilder();
        CriteriaQuery<Reservation> q = b.createQuery(Reservation.class);
        Root<Reservation> root = q.from(Reservation.class);
        root.fetch("tableId", JoinType.LEFT);
        root.fetch("userId", JoinType.LEFT);

        List<Predicate> predicates = buildFilters(params, b, root);
        q.select(root).where(predicates.toArray(Predicate[]::new)).orderBy(b.desc(root.get("createdAt")));

        TypedQuery<Reservation> query = entityManager.createQuery(q);
        applyPagination(query, params);
        return query.getResultList();
    }

    @Override
    public List<Reservation> getReservationsByUserId(int userId) {
        return entityManager
                .createQuery("SELECT r FROM Reservation r WHERE r.userId.id = :userId ORDER BY r.createdAt DESC",
                        Reservation.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public List<Reservation> getReservationsByTableId(int tableId) {
        return entityManager
                .createQuery("SELECT r FROM Reservation r WHERE r.tableId.id = :tableId ORDER BY r.createdAt DESC",
                        Reservation.class)
                .setParameter("tableId", tableId)
                .getResultList();
    }

    @Override
    public boolean hasTimeConflict(int tableId, Date startTime, Date endTime, Integer excludeReservationId) {
        CriteriaBuilder b = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> q = b.createQuery(Long.class);
        Root<Reservation> root = q.from(Reservation.class);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(b.equal(root.get("tableId").get("id"), tableId));
        predicates.add(b.not(root.get("status").in("CANCELLED", "COMPLETED")));
        predicates.add(b.or(
                b.and(b.lessThanOrEqualTo(root.get("startTime"), startTime),
                        b.greaterThan(root.get("endTime"), startTime)),
                b.and(b.lessThan(root.get("startTime"), endTime),
                        b.greaterThanOrEqualTo(root.get("endTime"), endTime)),
                b.and(b.greaterThanOrEqualTo(root.get("startTime"), startTime),
                        b.lessThanOrEqualTo(root.get("endTime"), endTime))));

        if (excludeReservationId != null) {
            predicates.add(b.notEqual(root.get("id"), excludeReservationId));
        }

        q.select(b.count(root)).where(predicates.toArray(Predicate[]::new));
        return entityManager.createQuery(q).getSingleResult() > 0;
    }

    @Override
    public long countReservations(Map<String, String> params) {
        CriteriaBuilder b = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> q = b.createQuery(Long.class);
        Root<Reservation> root = q.from(Reservation.class);

        List<Predicate> predicates = buildFilters(params, b, root);
        q.select(b.count(root)).where(predicates.toArray(Predicate[]::new));
        return entityManager.createQuery(q).getSingleResult();
    }

    private List<Predicate> buildFilters(Map<String, String> params, CriteriaBuilder b, Root<Reservation> root) {
        List<Predicate> predicates = new ArrayList<>();
        if (params == null) {
            return predicates;
        }

        String userId = params.get("userId");
        if (userId != null && !userId.isBlank()) {
            predicates.add(b.equal(root.get("userId").get("id"), Integer.parseInt(userId)));
        }

        String tableId = params.get("tableId");
        if (tableId != null && !tableId.isBlank()) {
            predicates.add(b.equal(root.get("tableId").get("id"), Integer.parseInt(tableId)));
        }

        String status = params.get("status");
        if (status != null && !status.isBlank()) {
            predicates.add(b.equal(root.get("status"), status));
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
