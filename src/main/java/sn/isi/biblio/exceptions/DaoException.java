package sn.isi.biblio.exceptions;

import java.sql.SQLException;

public class DaoException extends RuntimeException {
    public DaoException(String message, SQLException e) {
        super(message, e);
    }
}
