/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.ccc.repository;

import java.util.List;
import java.util.Map;

import com.ccc.pojo.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author Admin
 */
public interface TableRepository extends JpaRepository<RestaurantTable, Integer>, TableRepositoryCustom {

    List<RestaurantTable> getTables(Map<String, String> params);

    default RestaurantTable addOrUpdate(RestaurantTable t) {
        return save(t);
    }

    default void delete(int id) {
        deleteById(id);
    }

    @Override
    default RestaurantTable getById(Integer id) {
        return findById(id).orElse(null);
    }

    long countTables(Map<String, String> params);
}
