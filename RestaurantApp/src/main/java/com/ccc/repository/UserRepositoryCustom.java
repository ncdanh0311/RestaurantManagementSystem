package com.ccc.repository;

import com.ccc.pojo.User;
import java.util.List;
import java.util.Map;

public interface UserRepositoryCustom {

    List<User> getUsers(Map<String, String> params);

    boolean authenticate(String username, String password);
}
