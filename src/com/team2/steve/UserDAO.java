// Author: Dama Steve (Team 2) | Part: dao
package com.team2.steve;

import com.team2.cindy.User;
import java.util.List;

public interface UserDAO {
    List<User> findAll();
    User findByUsername(String username);
    void save(User user);         // id == 0 -> insert, otherwise update
    void delete(int id);
}
