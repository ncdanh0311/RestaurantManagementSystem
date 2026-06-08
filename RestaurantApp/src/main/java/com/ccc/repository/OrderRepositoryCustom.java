package com.ccc.repository;

import com.ccc.dto.ItemDto;
import com.ccc.pojo.OrderDetail;
import com.ccc.pojo.Orders;
import com.ccc.pojo.User;
import java.util.List;
import java.util.Map;

public interface OrderRepositoryCustom {

    Orders addOrder(Orders order, ItemDto items);

    List<Orders> getOrders(User u, Map<String, String> params);

    long countOrders(Map<String, String> params);

    List<OrderDetail> getOrderDetailsByOrderId(int orderId, User currentChef);

    List<OrderDetail> getOrderDetailsByOrderId(int orderId);

    boolean updateOrderStatus(int orderId, String status, Long transId);

    boolean updateOrderStatus(int orderId, String status);

    boolean hasUserPurchasedDish(User user, int dishId);
}
