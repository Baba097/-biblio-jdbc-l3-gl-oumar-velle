package sn.isi.biblio.dao.loan;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exceptions.DaoException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LoanDaoImpl implements LoanDao {

    private static final String SELECT_QUERY = """
            SELECT l.id AS loan_id, l.loan_date, l.due_date, l.return_date, l.penalty,
                   s.id AS student_id, s.student_number, s.last_name, s.first_name,
                   s.email, s.program, s.level,
                   b.id AS book_id, b.isbn, b.title, b.publication_year, b.publisher,
                   b.page_count, b.total_copies, b.available_copies
            FROM loan l
            JOIN student s ON s.id = l.student_id
            JOIN book b ON b.id = l.book_id
            """;

    @Override
    public Loan save(Loan loan) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            int loanId = insertLoan(cnx, loan);
            loan.setId(loanId);
            return findById(cnx, loanId).orElse(loan);
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de l'enregistrement de l'emprunt.", e);
        }
    }

    @Override
    public Loan save(Connection cnx, Loan loan) throws SQLException {
        int loanId = insertLoan(cnx, loan);
        return findById(cnx, loanId)
                .orElseThrow(() -> new SQLException("L'emprunt cree est introuvable."));
    }

    private int insertLoan(Connection cnx, Loan loan) throws SQLException {
        String sql = "INSERT INTO loan (student_id, book_id, loan_date, due_date, return_date, penalty) "
                + "VALUES (?, ?, COALESCE(?, CURRENT_DATE), ?, ?, ?)";
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, loan.getStudent().getId());
            ps.setInt(2, loan.getBook().getId());
            setDate(ps, 3, loan.getLoanDate());
            setDate(ps, 4, loan.getDueDate());
            setDate(ps, 5, loan.getReturnDate());
            ps.setInt(6, loan.getPenalty());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("La base de donnees n'a pas retourne l'identifiant de l'emprunt.");
    }

    @Override
    public boolean update(Loan loan) {
        String sql = "UPDATE loan SET student_id = ?, book_id = ?, loan_date = ?, due_date = ?, "
                + "return_date = ?, penalty = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, loan.getStudent().getId());
            ps.setInt(2, loan.getBook().getId());
            setDate(ps, 3, loan.getLoanDate());
            setDate(ps, 4, loan.getDueDate());
            setDate(ps, 5, loan.getReturnDate());
            ps.setInt(6, loan.getPenalty());
            ps.setInt(7, loan.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la modification de l'emprunt.", e);
        }
    }

    @Override
    public boolean delete(Integer loanId) {
        // On conserve les emprunts en cours pour ne pas desynchroniser le stock.
        String sql = "DELETE FROM loan WHERE id = ? AND return_date IS NOT NULL";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la suppression de l'emprunt.", e);
        }
    }

    @Override
    public Optional<Loan> findById(Integer loanId) {
        String sql = SELECT_QUERY + " WHERE l.id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche de l'emprunt.", e);
        }
    }

    @Override
    public Optional<Loan> findById(Connection cnx, Integer loanId) throws SQLException {
        String sql = SELECT_QUERY + " WHERE l.id = ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Loan> findAll() {
        return findLoans(SELECT_QUERY + " ORDER BY l.loan_date DESC, l.id DESC");
    }

    @Override
    public List<Loan> findActiveLoans() {
        return findLoans(SELECT_QUERY + " WHERE l.return_date IS NULL ORDER BY l.due_date, l.id");
    }

    @Override
    public List<Loan> findOverdueLoans() {
        return findLoans(SELECT_QUERY
                + " WHERE l.return_date IS NULL AND l.due_date < CURRENT_DATE ORDER BY l.due_date, l.id");
    }

    @Override
    public List<Loan> findByStudentId(Integer studentId) {
        return findLoans(SELECT_QUERY + " WHERE l.student_id = ? ORDER BY l.loan_date DESC, l.id DESC", studentId);
    }

    @Override
    public boolean lockStudent(Connection cnx, Integer studentId) throws SQLException {
        String sql = "SELECT id FROM student WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public Integer lockBookAndGetAvailableCopies(Connection cnx, Integer bookId) throws SQLException {
        String sql = "SELECT available_copies FROM book WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("available_copies") : null;
            }
        }
    }

    @Override
    public int countActiveLoansByStudent(Connection cnx, Integer studentId) throws SQLException {
        return count(cnx, "SELECT COUNT(*) FROM loan WHERE student_id = ? AND return_date IS NULL", studentId);
    }

    @Override
    public int countOverdueLoansByStudent(Connection cnx, Integer studentId) throws SQLException {
        return count(cnx, "SELECT COUNT(*) FROM loan "
                + "WHERE student_id = ? AND return_date IS NULL AND due_date < CURRENT_DATE", studentId);
    }

    @Override
    public boolean decrementAvailableCopies(Connection cnx, Integer bookId) throws SQLException {
        String sql = "UPDATE book SET available_copies = available_copies - 1 "
                + "WHERE id = ? AND available_copies > 0";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public Optional<ReturnInfo> lockLoanForReturn(Connection cnx, Integer loanId) throws SQLException {
        String sql = "SELECT book_id, due_date, return_date FROM loan WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new ReturnInfo(
                        rs.getInt("book_id"),
                        toLocalDate(rs.getDate("due_date")),
                        toLocalDate(rs.getDate("return_date"))
                ));
            }
        }
    }

    @Override
    public boolean markReturned(Connection cnx, Integer loanId, LocalDate returnDate, int penalty)
            throws SQLException {
        String sql = "UPDATE loan SET return_date = ?, penalty = ? WHERE id = ? AND return_date IS NULL";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(returnDate));
            ps.setInt(2, penalty);
            ps.setInt(3, loanId);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean incrementAvailableCopies(Connection cnx, Integer bookId) throws SQLException {
        String sql = "UPDATE book SET available_copies = available_copies + 1 "
                + "WHERE id = ? AND available_copies < total_copies";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() == 1;
        }
    }

    private List<Loan> findLoans(String sql, Integer... parameters) {
        List<Loan> loans = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) {
                ps.setInt(i + 1, parameters[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    loans.add(mapRow(rs));
                }
            }
            return loans;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recuperation des emprunts.", e);
        }
    }

    private int count(Connection cnx, String sql, Integer id) throws SQLException {
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Loan mapRow(ResultSet rs) throws SQLException {
        Student student = new Student(
                rs.getInt("student_id"),
                rs.getString("student_number"),
                rs.getString("last_name"),
                rs.getString("first_name"),
                rs.getString("email"),
                rs.getString("program"),
                rs.getString("level")
        );
        Book book = new Book(
                rs.getInt("book_id"),
                rs.getString("isbn"),
                rs.getString("title"),
                rs.getInt("publication_year"),
                rs.getString("publisher"),
                rs.getInt("page_count"),
                rs.getInt("total_copies"),
                rs.getInt("available_copies"),
                null,
                null
        );
        return new Loan(
                rs.getInt("loan_id"), student, book,
                toLocalDate(rs.getDate("loan_date")),
                toLocalDate(rs.getDate("due_date")),
                toLocalDate(rs.getDate("return_date")),
                rs.getInt("penalty")
        );
    }

    private void setDate(PreparedStatement ps, int index, LocalDate value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.DATE);
        } else {
            ps.setDate(index, Date.valueOf(value));
        }
    }

    private LocalDate toLocalDate(Date value) {
        return value == null ? null : value.toLocalDate();
    }
}
