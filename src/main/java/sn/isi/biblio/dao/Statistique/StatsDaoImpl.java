package sn.isi.biblio.dao.Statistique;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exceptions.DaoException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StatsDaoImpl implements StatsDao {

    @Override
    public List<LabelTotal> topBorrowedBooks(int limit) {
        String sql = "SELECT b.title AS label, COUNT(l.id) AS total "
                + "FROM book b JOIN loan l ON l.book_id = b.id "
                + "GROUP BY b.id, b.title ORDER BY total DESC, b.title ASC LIMIT ?";
        return queryLabelTotals(sql, limit);
    }

    @Override
    public List<LabelTotal> loansByCategory() {
        String sql = "SELECT c.label AS label, COUNT(l.id) AS total "
                + "FROM category c LEFT JOIN book b ON b.category_id = c.id "
                + "LEFT JOIN loan l ON l.book_id = b.id "
                + "GROUP BY c.id, c.label ORDER BY total DESC, c.label ASC";
        return queryLabelTotals(sql);
    }

    @Override
    public List<LabelTotal> topStudents(int limit) {
        String sql = "SELECT CONCAT(s.first_name, ' ', s.last_name) AS label, COUNT(l.id) AS total "
                + "FROM student s JOIN loan l ON l.student_id = s.id "
                + "GROUP BY s.id, s.first_name, s.last_name "
                + "ORDER BY total DESC, s.last_name ASC LIMIT ?";
        return queryLabelTotals(sql, limit);
    }

    @Override
    public BigDecimal occupancyRate() {
        String sql = "SELECT COALESCE("
                + "SUM(total_copies - available_copies) * 100.0 / NULLIF(SUM(total_copies), 0), 0) AS rate "
                + "FROM book";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                BigDecimal rate = rs.getBigDecimal("rate");
                return rate == null ? BigDecimal.ZERO : rate;
            }
            return BigDecimal.ZERO;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors du calcul du taux d'occupation.", e);
        }
    }

    private List<LabelTotal> queryLabelTotals(String sql, Integer... parameters) {
        List<LabelTotal> rows = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) {
                ps.setInt(i + 1, parameters[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new LabelTotal(rs.getString("label"), rs.getLong("total")));
                }
            }
            return rows;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recuperation des statistiques.", e);
        }
    }
}
