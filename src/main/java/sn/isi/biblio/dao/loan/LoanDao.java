package sn.isi.biblio.dao.loan;

import sn.isi.biblio.dao.GenericDao;
import sn.isi.biblio.model.Loan;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LoanDao extends GenericDao<Loan, Integer> {
    boolean lockStudent(Connection cnx, Integer studentId) throws SQLException;
    Integer lockBookAndGetAvailableCopies(Connection cnx, Integer bookId) throws SQLException;
    int countActiveLoansByStudent(Connection cnx, Integer studentId) throws SQLException;
    int countOverdueLoansByStudent(Connection cnx, Integer studentId) throws SQLException;
    Loan save(Connection cnx, Loan loan) throws SQLException;
    boolean decrementAvailableCopies(Connection cnx, Integer bookId) throws SQLException;
    Optional<ReturnInfo> lockLoanForReturn(Connection cnx, Integer loanId) throws SQLException;
    boolean markReturned(Connection cnx, Integer loanId, LocalDate returnDate, int penalty) throws SQLException;
    boolean incrementAvailableCopies(Connection cnx, Integer bookId) throws SQLException;
    Optional<Loan> findById(Connection cnx, Integer loanId) throws SQLException;
    List<Loan> findActiveLoans();
    List<Loan> findOverdueLoans();
    List<Loan> findByStudentId(Integer studentId);
    record ReturnInfo(Integer bookId, LocalDate dueDate, LocalDate returnDate) {
    }
}
