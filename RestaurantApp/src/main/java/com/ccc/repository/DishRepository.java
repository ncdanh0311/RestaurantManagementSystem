/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ccc.repository;

import java.util.List;
import java.util.Map;

import com.ccc.pojo.Dish;
import com.ccc.pojo.User;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author Admin
 */
public interface DishRepository extends JpaRepository<Dish, Integer>, DishRepositoryCustom {

    List<Dish> getDishs(Map<String, String> params);

    List<Dish> getDishs(Map<String, String> params, User currentUser);

    default Dish getDishById(Integer id) {
        return findById(id).orElse(null);
    }

    default void saveDish(Dish dish) {
        save(dish);
    }

    default void updateDish(Dish dish) {
        save(dish);
    }

    default void deleteDish(Integer id) {
        deleteById(id);
    }

    void transferDishes(int fromUserId, int toUserId);
}
