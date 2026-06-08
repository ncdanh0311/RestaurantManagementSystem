/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.ccc.repository;

import java.util.Date;
import java.util.List;
import java.util.Map;

import com.ccc.pojo.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author Admin
 */
public interface ReservationRepository extends JpaRepository<Reservation, Integer>, ReservationRepositoryCustom {

    List<Reservation> getReservations(Map<String, String> params);

    default Reservation addOrUpdate(Reservation r) {
        return save(r);
    }

    default void delete(int id) {
        deleteById(id);
    }

    @Override
    default Reservation getById(Integer id) {
        return findById(id).orElse(null);
    }

    List<Reservation> getReservationsByUserId(int userId);

    List<Reservation> getReservationsByTableId(int tableId);

    boolean hasTimeConflict(int tableId, Date startTime, Date endTime, Integer excludeReservationId);

    long countReservations(Map<String, String> params);
}
