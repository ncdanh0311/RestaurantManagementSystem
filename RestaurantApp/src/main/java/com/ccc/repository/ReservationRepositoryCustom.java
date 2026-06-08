package com.ccc.repository;

import com.ccc.pojo.Reservation;
import java.util.Date;
import java.util.List;
import java.util.Map;

public interface ReservationRepositoryCustom {

    List<Reservation> getReservations(Map<String, String> params);

    List<Reservation> getReservationsByUserId(int userId);

    List<Reservation> getReservationsByTableId(int tableId);

    boolean hasTimeConflict(int tableId, Date startTime, Date endTime, Integer excludeReservationId);

    long countReservations(Map<String, String> params);
}
