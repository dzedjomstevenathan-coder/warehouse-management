// Author: Dama Steve (Team 2) | Part: dao
package com.team2.steve;

import com.team2.cindy.Product;
import java.util.List;

/** Contract for product storage. Only DAO classes talk to the database. */
public interface ProductDAO {
    List<Product> findAll();
    Product findById(int id);
    void save(Product product);   // id == 0 -> insert, otherwise update
    void delete(int id);
}
