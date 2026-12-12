// Author: Mohammed Diabel (Team 2) | Part: database
package com.team2.diabel;

/** Unchecked wrapper so the rest of the app doesn't need try/catch around every SQL call. */
public class DataAccessException extends RuntimeException {
    public DataAccessException(Throwable cause) {
        super("Database error: " + cause.getMessage(), cause);
    }
}
