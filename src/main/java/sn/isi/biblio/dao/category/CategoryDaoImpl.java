package sn.isi.biblio.dao.category;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exceptions.DaoException;
import sn.isi.biblio.model.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.Optional;
import java.util.List;

public class CategoryDaoImpl implements CategoryDao{

    //INSERTION D'UNE CATEGORIE
    @Override
    public Category save(Category category) {
        String sql = "INSERT INTO category (label) VALUES (?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, category.getLabel());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    category.setId(keys.getInt(1));
                }
            }
            return category;
        } catch (SQLException e) {
            throw new DaoException("Une erreur est apparue lors de la sauvegarde de la catégorie", e);
        }
    }


    //MOFICATION D'UNE CATEGORIE
    @Override
    public boolean update(Category category) {
        String sql = "UPDATE category SET label = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, category.getLabel());
            ps.setInt(2, category.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Une erreur est apparue lors de la modification de la categorie", e);
        }
    }


    //SUPPRESSION D'UNE CATEGORIE
    @Override
    public boolean delete(Integer categoryId) {
        String sql = "DELETE FROM category WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Une erreur est apparue lors de la suppression", e);
        }
    }


    //RECHERCHE D'UNE CATEGORIE PAR ID
    @Override
    public Optional<Category> findById(Integer categoryId) {
        String sql = "SELECT * FROM category WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Une erreur est apparue lors de la recherche", e);
        }
        return Optional.empty();
    }


    //RECHERCHE D'UNE CATEGORIE PAR LABEL
    @Override
    public Optional<Category> findByLabel(String label) {
        String sql = "SELECT * FROM category WHERE LOWER(label) = LOWER(?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql))
        {
            ps.setString(1, label);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Une erreur est apparue lors de la recherche",e);
        }
        return Optional.empty();
    }


    //AFFICHAGE DE TOUTE LES CATEGORIE
    @Override
    public List<Category> findAll() {
        String sql = "SELECT * FROM category ORDER BY label";
        List<Category> categories = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    categories.add(mapRow(rs));
                }
            }
            return categories;
        } catch (SQLException e) {
            throw new DaoException("Une erreur est apparue lors de la récupération des categories", e);
        }
    }


    //COMPTER LE NOMBRE DE LIVRE PAR CATEGORIE
    @Override
    public int countBooksByCategory(Integer categoryId) {
        String sql = "SELECT COUNT(*) FROM book WHERE category_id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DaoException("Une erreur est apparue lors de l'affichage", e);
        }
    }


    public Category mapRow(ResultSet rs) throws SQLException {
        Category category = new Category();
        category.setId(rs.getInt("Id"));
        category.setLabel(rs.getString("label"));
        return category;
    }
}
