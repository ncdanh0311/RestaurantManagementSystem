/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.ccc.repository;

import java.util.List;

import com.ccc.pojo.Rating;
import com.ccc.pojo.User;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author Admin
 */
public interface RatingRepository extends JpaRepository<Rating, Integer> {

    List<Rating> findByDishId_IdOrderByCreatedAtDesc(int dishId);

    Rating findByUserIdAndDishId_Id(User user, int dishId);

    default Rating addRating(Rating r) {
        return save(r);
    }

    default Rating updateRating(Rating r) {
        return save(r);
    }

    default List<Rating> getRatingsByDishId(int dishId) {
        return findByDishId_IdOrderByCreatedAtDesc(dishId);
    }

    default Rating getRatingByUserAndDish(User user, int dishId) {
        return findByUserIdAndDishId_Id(user, dishId);
    }
}
