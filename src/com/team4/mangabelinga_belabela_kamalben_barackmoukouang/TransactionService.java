// Author: Manga Belinga, Bela Bela, Kamal Ben, Barack Moukouang (Team 4) | Part: history
package com.team4.mangabelinga_belabela_kamalben_barackmoukouang;

import com.team2.steve.TransactionDAO;
import com.team2.cindy.Transaction;
import java.util.ArrayList;
import java.util.List;

/** Transaction history with simple filters. */
public class TransactionService {
    private final TransactionDAO transactionDAO;

    public TransactionService(TransactionDAO transactionDAO) {
        this.transactionDAO = transactionDAO;
    }

    public List<Transaction> all() {
        return transactionDAO.findAll();
    }

    /** @param type SALE, RESTOCK or null/"All"; @param text matches product, user or date */
    public List<Transaction> filter(String type, String text) {
        String t = text == null ? "" : text.toLowerCase().trim();
        List<Transaction> out = new ArrayList<>();
        for (Transaction tx : transactionDAO.findAll()) {
            boolean typeOk = type == null || type.equals("All") || tx.getType().equals(type);
            boolean textOk = t.isEmpty()
                    || tx.getProductName().toLowerCase().contains(t)
                    || (tx.getUsername() != null && tx.getUsername().toLowerCase().contains(t))
                    || tx.getCreatedAt().contains(t);
            if (typeOk && textOk) {
                out.add(tx);
            }
        }
        return out;
    }
}
