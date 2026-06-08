package com.ccc.repository;

import com.ccc.pojo.RestaurantTable;
import java.util.List;
import java.util.Map;

public interface TableRepositoryCustom {

    List<RestaurantTable> getTables(Map<String, String> params);

    long countTables(Map<String, String> params);
}
