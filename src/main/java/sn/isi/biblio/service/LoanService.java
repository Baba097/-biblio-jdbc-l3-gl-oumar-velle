package sn.isi.biblio.service;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.loan.LoanDao;
import sn.isi.biblio.dao.loan.LoanDaoImpl;
import sn.isi.biblio.exceptions.BusinessRuleException;
import sn.isi.biblio.exceptions.DaoException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

public class LoanService {

    private static final int MAX_ACTIVE_LOANS = 3;
    private static final int DAILY_LATE_FEE = 100;

    private final LoanDaoImpl loanDao;

    public LoanService(LoanDaoImpl loanDao) {
        this.loanDao = loanDao;
    }

    public Loan borrowBook(Integer studentId, Integer bookId) {
        requirePositiveId(studentId, "L'identifiant de l'etudiant");
        requirePositiveId(bookId, "L'identifiant du livre");

        return inTransaction("L'enregistrement de l'emprunt a echoue.", cnx -> {
            if (!loanDao.lockStudent(cnx, studentId)) {
                throw new BusinessRuleException("Cet etudiant n'existe pas.");
            }
            if (loanDao.countOverdueLoansByStudent(cnx, studentId) > 0) {
                throw new BusinessRuleException("Cet etudiant a un emprunt en retard.");
            }
            if (loanDao.countActiveLoansByStudent(cnx, studentId) >= MAX_ACTIVE_LOANS) {
                throw new BusinessRuleException("Un etudiant ne peut pas avoir plus de 3 emprunts en cours.");
            }

            Integer availableCopies = loanDao.lockBookAndGetAvailableCopies(cnx, bookId);
            if (availableCopies == null) {
                throw new BusinessRuleException("Ce livre n'existe pas.");
            }
            if (availableCopies < 1) {
                throw new BusinessRuleException("Aucun exemplaire de ce livre n'est disponible.");
            }

            LocalDate loanDate = LocalDate.now();
            Loan requested = new Loan(null, studentWithId(studentId), bookWithId(bookId),
                    loanDate, loanDate.plusDays(14), null, 0);
            Loan saved = loanDao.save(cnx, requested);
            if (!loanDao.decrementAvailableCopies(cnx, bookId)) {
                throw new BusinessRuleException("Aucun exemplaire de ce livre n'est disponible.");
            }
            return saved;
        });
    }

    public Loan returnBook(Integer loanId) {
        requirePositiveId(loanId, "L'identifiant de l'emprunt");

        return inTransaction("Le retour du livre a echoue.", cnx -> {
            LoanDao.ReturnInfo loan = loanDao.lockLoanForReturn(cnx, loanId)
                    .orElseThrow(() -> new BusinessRuleException("Cet emprunt n'existe pas."));
            if (loan.returnDate() != null) {
                throw new BusinessRuleException("Cet emprunt a deja ete cloture.");
            }

            LocalDate returnedOn = LocalDate.now();
            long lateDays = Math.max(0, ChronoUnit.DAYS.between(loan.dueDate(), returnedOn));
            long calculatedPenalty = lateDays * DAILY_LATE_FEE;
            int penalty = (int) Math.min(calculatedPenalty, Integer.MAX_VALUE);

            if (!loanDao.markReturned(cnx, loanId, returnedOn, penalty)) {
                throw new BusinessRuleException("L'emprunt a deja ete cloture.");
            }
            if (!loanDao.incrementAvailableCopies(cnx, loan.bookId())) {
                throw new BusinessRuleException("Le stock du livre ne peut pas etre incremente.");
            }
            return loanDao.findById(cnx, loanId)
                    .orElseThrow(() -> new SQLException("L'emprunt retourne est introuvable."));
        });
    }

    public Optional<Loan> findById(Integer loanId) {
        if (loanId == null || loanId <= 0) {
            return Optional.empty();
        }
        return loanDao.findById(loanId);
    }

    public List<Loan> findAll() {
        return loanDao.findAll();
    }

    public List<Loan> findActiveLoans() {
        return loanDao.findActiveLoans();
    }

    public List<Loan> findOverdueLoans() {
        return loanDao.findOverdueLoans();
    }

    public List<Loan> findByStudentId(Integer studentId) {
        requirePositiveId(studentId, "L'identifiant de l'etudiant");
        return loanDao.findByStudentId(studentId);
    }

    private <T> T inTransaction(String errorMessage, TransactionWork<T> work) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            try {
                cnx.setAutoCommit(false);
                T result = work.execute(cnx);
                cnx.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                rollback(cnx, e);
                if (e instanceof SQLException sqlException) {
                    throw new DaoException(errorMessage, sqlException);
                }
                throw (RuntimeException) e;
            }
        } catch (SQLException e) {
            throw new DaoException(errorMessage, e);
        }
    }

    private void rollback(Connection cnx, Exception originalError) {
        try {
            cnx.rollback();
        } catch (SQLException rollbackError) {
            originalError.addSuppressed(rollbackError);
        }
    }

    private void requirePositiveId(Integer id, String label) {
        if (id == null || id <= 0) {
            throw new BusinessRuleException(label + " doit etre un entier positif.");
        }
    }

    private Student studentWithId(Integer id) {
        Student student = new Student();
        student.setId(id);
        return student;
    }

    private Book bookWithId(Integer id) {
        Book book = new Book();
        book.setId(id);
        return book;
    }

    @FunctionalInterface
    private interface TransactionWork<T> {
        T execute(Connection cnx) throws SQLException;
    }
}
