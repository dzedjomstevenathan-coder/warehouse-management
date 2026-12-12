// Author: Dama Steve (Team 2) | Part: dao
package com.team2.steve;

import com.team2.cindy.Transaction;
import java.util.List;

public interface TransactionDAO {
    List<Transaction> findAll();  // newest first
    void save(Transaction t);
}
