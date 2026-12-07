package sn.isi.biblio.dao.student;

import sn.isi.biblio.dao.GenericDao;
import sn.isi.biblio.model.Student;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StudentDao extends GenericDao<Student, Integer> {
    Optional<Student> findByStudentNumber(String studentNumber);

    Optional<Student> findByEmail(String email);

    List<Student> searchByName(String name);

    List<LoanHistory> findLoanHistory(Integer studentId);

    int countLoansByStudent(Integer studentId);

    // Resumé des informations utiles a l'historique, avec le titre du livre.
    record LoanHistory(Integer id, String bookTitle, String isbn, LocalDate loanDate,
                       LocalDate dueDate, LocalDate returnDate, int penalty) {
    }
}
