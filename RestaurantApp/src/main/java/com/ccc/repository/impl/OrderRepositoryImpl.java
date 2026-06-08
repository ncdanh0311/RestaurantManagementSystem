package com.ccc.repository.impl;

import com.ccc.dto.ItemDto;
import com.ccc.pojo.Dish;
import com.ccc.pojo.OrderDetail;
import com.ccc.pojo.Orders;
import com.ccc.pojo.User;
import com.ccc.repository.OrderRepositoryCustom;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class OrderRepositoryImpl implements OrderRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Value("${orders.page-size:10}")
    private int pageSize;

    @Override
    public Orders addOrder(Orders order, ItemDto items) {
        entityManager.persist(order);

        for (var item : items.getItems()) {
            OrderDetail detail = new OrderDetail();
            detail.setDishId(entityManager.find(Dish.class, item.getId()));
            detail.setQuantity(item.getQuantity());
            detail.setUnitPrice(item.getPrice());
            detail.setOrderId(order);
            entityManager.persist(detail);
        }

        return order;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Orders> getOrders(User user, Map<String, String> params) {
        CriteriaBuilder b = entityManager.getCriteriaBuilder();
        CriteriaQuery<Orders> q = b.createQuery(Orders.class);
        Root<Orders> root = q.from(Orders.class);

        switch (user.getUserRole()) {
            case ROLE_ADMIN -> q.select(root);
            case ROLE_CHEF -> {
                Join<Orders, OrderDetail> orderJoin = root.join("orderDetailSet", JoinType.INNER);
                Join<OrderDetail, Dish> dishJoin = orderJoin.join("dishId", JoinType.INNER);
                q.select(root).distinct(true).where(b.equal(dishJoin.get("userId").get("id"), user.getId()));
            }
            default -> q.select(root).where(b.equal(root.get("userId").get("id"), user.getId()));
        }

        q.orderBy(b.desc(root.get("createdAt")));
        TypedQuery<Orders> query = entityManager.createQuery(q);
        applyPagination(query, params);
        return query.getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countOrders(Map<String, String> params) {
        CriteriaBuilder b = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> q = b.createQuery(Long.class);
        Root<Orders> root = q.from(Orders.class);
        q.select(b.count(root));
        return entityManager.createQuery(q).getSingleResult();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDetail> getOrderDetailsByOrderId(int orderId) {
        CriteriaBuilder b = entityManager.getCriteriaBuilder();
        CriteriaQuery<OrderDetail> q = b.createQuery(OrderDetail.class);
        Root<OrderDetail> root = q.from(OrderDetail.class);
        root.fetch("dishId", JoinType.LEFT).fetch("userId", JoinType.LEFT);
        root.fetch("orderId", JoinType.LEFT).fetch("userId", JoinType.LEFT);

        q.select(root).where(b.equal(root.get("orderId").get("id"), orderId));
        return entityManager.createQuery(q).getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDetail> getOrderDetailsByOrderId(int orderId, User currentChef) {
        CriteriaBuilder b = entityManager.getCriteriaBuilder();
        CriteriaQuery<OrderDetail> q = b.createQuery(OrderDetail.class);
        Root<OrderDetail> root = q.from(OrderDetail.class);
        root.fetch("dishId", JoinType.INNER);
        root.fetch("orderId", JoinType.INNER);

        q.select(root).distinct(true).where(
                b.and(
                        b.equal(root.get("orderId").get("id"), orderId),
                        b.equal(root.get("dishId").get("userId").get("id"), currentChef.getId())));

        return entityManager.createQuery(q).getResultList();
    }

    @Override
    public boolean updateOrderStatus(int orderId, String status, Long transId) {
        Orders order = entityManager.find(Orders.class, orderId);
        if (order == null) {
            return false;
        }

        order.setStatusPay(status);
        order.setTransactionId(String.valueOf(transId));
        entityManager.merge(order);
        return true;
    }

    @Override
    public boolean updateOrderStatus(int orderId, String status) {
        Orders order = entityManager.find(Orders.class, orderId);
        if (order == null) {
            return false;
        }

        order.setStatusPay(status);
        entityManager.merge(order);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasUserPurchasedDish(User user, int dishId) {
        CriteriaBuilder b = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> q = b.createQuery(Long.class);
        Root<Orders> root = q.from(Orders.class);
        Join<Orders, OrderDetail> orderJoin = root.join("orderDetailSet", JoinType.INNER);

        q.select(b.count(root)).where(
                b.and(
                        b.equal(root.get("userId").get("id"), user.getId()),
                        b.equal(root.get("statusPay"), "COMPLETED"),
                        b.equal(orderJoin.get("dishId").get("id"), dishId)));

        Long count = entityManager.createQuery(q).getSingleResult();
        return count != null && count > 0;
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
