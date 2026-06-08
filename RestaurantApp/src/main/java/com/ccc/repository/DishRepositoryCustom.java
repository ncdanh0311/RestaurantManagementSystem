package com.ccc.repository;

import com.ccc.pojo.Dish;
import com.ccc.pojo.User;
import java.util.List;
import java.util.Map;

public interface DishRepositoryCustom {

    List<Dish> getDishs(Map<String, String> params);

    List<Dish> getDishs(Map<String, String> params, User currentUser);

    void transferDishes(int fromUserId, int toUserId);
}
