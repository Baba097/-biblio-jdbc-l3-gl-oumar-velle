package sn.isi.biblio.dao.student;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exceptions.DaoException;
import sn.isi.biblio.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDaoImpl implements StudentDao {

    @Override
    public Student save(Student student) {
        String sql = "INSERT INTO student (student_number, last_name, first_name, email, program, level) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindStudent(ps, student);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    student.setId(keys.getInt(1));
                }
            }
            return student;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de l'enregistrement de l'etudiant.", e);
        }
    }

    @Override
    public boolean update(Student student) {
        String sql = "UPDATE student SET student_number = ?, last_name = ?, first_name = ?, "
                + "email = ?, program = ?, level = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            bindStudent(ps, student);
            ps.setInt(7, student.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la modification de l'etudiant.", e);
        }
    }

    @Override
    public boolean delete(Integer studentId) {
        String sql = "DELETE FROM student WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la suppression de l'etudiant.", e);
        }
    }

    @Override
    public Optional<Student> findById(Integer studentId) {
        String sql = "SELECT * FROM student WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche de l'etudiant.", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Student> findByStudentNumber(String studentNumber) {
        String sql = "SELECT * FROM student WHERE LOWER(student_number) = LOWER(?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, studentNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche du numero etudiant.", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Student> findByEmail(String email) {
        String sql = "SELECT * FROM student WHERE LOWER(email) = LOWER(?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche de l'adresse e-mail.", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Student> searchByName(String name) {
        String sql = "SELECT * FROM student "
                + "WHERE LOWER(last_name) LIKE LOWER(?) OR LOWER(first_name) LIKE LOWER(?) "
                + "OR LOWER(CONCAT(first_name, ' ', last_name)) LIKE LOWER(?) "
                + "OR LOWER(CONCAT(last_name, ' ', first_name)) LIKE LOWER(?) "
                + "ORDER BY last_name, first_name";
        List<Student> students = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            String pattern = "%" + name.trim() + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(mapRow(rs));
                }
            }
            return students;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche des etudiants par nom.", e);
        }
    }

    @Override
    public List<LoanHistory> findLoanHistory(Integer studentId) {
        String sql = "SELECT l.id AS loan_id, b.title AS book_title, b.isbn, "
                + "l.loan_date, l.due_date, l.return_date, l.penalty "
                + "FROM loan l JOIN book b ON b.id = l.book_id "
                + "WHERE l.student_id = ? ORDER BY l.loan_date DESC, l.id DESC";
        List<LoanHistory> history = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    history.add(new LoanHistory(
                            rs.getInt("loan_id"),
                            rs.getString("book_title"),
                            rs.getString("isbn"),
                            toLocalDate(rs.getDate("loan_date")),
                            toLocalDate(rs.getDate("due_date")),
                            toLocalDate(rs.getDate("return_date")),
                            rs.getInt("penalty")
                    ));
                }
            }
            return history;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recuperation de l'historique des emprunts.", e);
        }
    }

    @Override
    public List<Student> findAll() {
        String sql = "SELECT * FROM student ORDER BY last_name, first_name";
        List<Student> students = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                students.add(mapRow(rs));
            }
            return students;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recuperation des etudiants.", e);
        }
    }

    // Utilise le nombre d'emprunts pour proteger les etudiants deja references.
    @Override
    public int countLoansByStudent(Integer studentId) {
        String sql = "SELECT COUNT(*) FROM loan WHERE student_id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors du comptage des emprunts de l'etudiant.", e);
        }
    }

    private void bindStudent(PreparedStatement ps, Student student) throws SQLException {
        ps.setString(1, student.getStudentNumber());
        ps.setString(2, student.getLastName());
        ps.setString(3, student.getFirstName());
        ps.setString(4, student.getEmail());
        ps.setString(5, student.getProgram());
        ps.setString(6, student.getLevel());
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("student_number"),
                rs.getString("last_name"),
                rs.getString("first_name"),
                rs.getString("email"),
                rs.getString("program"),
                rs.getString("level")
        );
    }

    private LocalDate toLocalDate(java.sql.Date date) {
        return date == null ? null : date.toLocalDate();
    }
}
