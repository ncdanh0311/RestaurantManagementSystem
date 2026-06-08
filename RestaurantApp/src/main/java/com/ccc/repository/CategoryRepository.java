/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ccc.repository;

import com.ccc.pojo.Category;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author Admin
 */
public interface CategoryRepository extends JpaRepository<Category, Integer> {

    default List<Category> getCates() {
        return findAll();
    }

    default Category addOrUpdate(Category c) {
        return save(c);
    }

    default void delete(int id) {
        deleteById(id);
    }

    @Override
    default Category getById(Integer id) {
        return findById(id).orElse(null);
    }
}
