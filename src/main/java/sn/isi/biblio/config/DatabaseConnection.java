package sn.isi.biblio.config;


import sn.isi.biblio.exceptions.DaoException;

import java.sql.*;

public final class DatabaseConnection {

    private DatabaseConnection(){
        throw new UnsupportedOperationException("Cannot instantiate DatabaseConnection");
    }

    public static Connection getConnection() {
        try {
            final String url = ReadProperties.get("db.url");
            final String username = ReadProperties.get("db.username");
            final String password = ReadProperties.get("db.password");
            return DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            throw new DaoException("Impossible d'établir la connexion à la base de données", e);
        }
    }

}
