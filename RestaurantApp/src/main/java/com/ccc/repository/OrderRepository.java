/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ccc.repository;

import java.util.List;
import java.util.Map;

import com.ccc.dto.ItemDto;
import com.ccc.pojo.OrderDetail;
import com.ccc.pojo.Orders;
import com.ccc.pojo.User;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author Admin
 */
public interface OrderRepository extends JpaRepository<Orders, Integer>, OrderRepositoryCustom {

    Orders addOrder(Orders order, ItemDto items);

    List<Orders> getOrders(User u, Map<String, String> params);

    long countOrders(Map<String, String> params);

    default Orders getOrderById(int orderId) {
        return findById(orderId).orElse(null);
    }

    List<OrderDetail> getOrderDetailsByOrderId(int orderId, User currentChef);

    List<OrderDetail> getOrderDetailsByOrderId(int orderId);

    default void updateOrder(Orders order) {
        save(order);
    }

    boolean updateOrderStatus(int orderId, String status, Long transId);

    boolean updateOrderStatus(int orderId, String status);

    boolean hasUserPurchasedDish(User user, int dishId);
}
