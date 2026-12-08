package sn.isi.biblio.dao.author;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exceptions.DaoException;
import sn.isi.biblio.model.Author;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AuthorDaoImpl implements AuthorDao{

    @Override
    public Author save(Author author) {
        String sql = "INSERT INTO author (last_name, first_name, nationality) VALUES (?, ?, ?)";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindAuthor(ps, author);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    author.setId(keys.getInt(1));
                }
            }
            return author;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de l'enregistrement de l'author.", e);
        }
    }


    @Override
    public boolean update(Author author) {
        String sql = "UPDATE author SET last_name = ?, first_name = ?, nationality = ? WHERE id = ? ";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            bindAuthor(ps, author);
            ps.setInt(4, author.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la modification de l'author.", e);
        }
    }

    @Override
    public boolean delete(Integer authorId) {
        String sql = "DELETE FROM author WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, authorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la suppression de l'author.", e);
        }
    }

    @Override
    public Optional<Author> findById(Integer authorId) {
        String sql = "SELECT * FROM author WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, authorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche de l'auteur.", e);
        }
        return Optional.empty();
    }


    @Override
    public List<Author> searchByName(String name) {
        String sql = "SELECT * FROM author "
                + "WHERE LOWER(last_name) LIKE LOWER(?) OR LOWER(first_name) LIKE LOWER(?) "
                + "OR LOWER(CONCAT(first_name, ' ', last_name)) LIKE LOWER(?) "
                + "OR LOWER(CONCAT(last_name, ' ', first_name)) LIKE LOWER(?) "
                + "ORDER BY last_name, first_name";
        List<Author> authors = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            String pattern = "%" + name.trim() + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    authors.add(mapRow(rs));
                }
            }
            return authors;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche de l'autheur par nom.", e);
        }
    }

    @Override
    public List<Author> findAll() {
        String sql = "SELECT * FROM author ORDER BY last_name, first_name";
        List<Author> authors = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                authors.add(mapRow(rs));
            }
            return authors;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la récupération des auteurs.", e);
        }
    }

    @Override
    public List<Author> searchByNationality(String nationality) {
        String sql = "SELECT * FROM author WHERE LOWER(nationality) LIKE LOWER(?)";
        List<Author> authors = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            String pattern = "%" + nationality.trim() + "%";
            ps.setString(1, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    authors.add(mapRow(rs));
                }
            }
            return authors;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche par nationalité.", e);
        }
    }


    //COMPTER LE NOMBRE DE LIVRE PAR CATEGORIE
    @Override
    public int countBooksByAuthor(Integer authorId) {
        String sql = "SELECT COUNT(*) FROM book WHERE author_id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, authorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DaoException("Une erreur est apparue lors de l'affichage", e);
        }
    }


    private void bindAuthor(PreparedStatement ps, Author author) throws SQLException {
        ps.setString(1, author.getLastName());
        ps.setString(2, author.getFirstName());
        ps.setString(3, author.getNationality());
    }


        public Author mapRow(ResultSet rs) throws SQLException {
        Author author = new Author();
        author.setId(rs.getInt("id"));
        author.setFirstName(rs.getString("first_name"));
        author.setLastName(rs.getString("last_name"));
        author.setNationality(rs.getString("nationality"));
        return author;
    }
}
