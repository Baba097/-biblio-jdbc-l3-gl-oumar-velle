package sn.isi.biblio.service;

import sn.isi.biblio.dao.student.StudentDao;
import sn.isi.biblio.dao.student.StudentDaoImpl;
import sn.isi.biblio.exceptions.BusinessRuleException;
import sn.isi.biblio.model.Student;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public class StudentService {

    private static final Set<String> ALLOWED_LEVELS = Set.of("L1", "L2", "L3", "M1", "M2");
    private final StudentDaoImpl studentDao;

    public StudentService(StudentDaoImpl studentDao) {
        this.studentDao = studentDao;
    }

    public Student save(Student student) {
        normalizeAndValidate(student);
        checkUniqueFields(student);
        return studentDao.save(student);
    }

    public boolean update(Student student) {
        normalizeAndValidate(student);
        if (student.getId() == null || findById(student.getId()).isEmpty()) {
            throw new BusinessRuleException("Cet etudiant n'existe pas.");
        }
        checkUniqueFields(student);
        return studentDao.update(student);
    }

    public boolean delete(Integer studentId) {
        if (studentId == null || findById(studentId).isEmpty()) {
            throw new BusinessRuleException("Cet etudiant n'existe pas.");
        }
        if (countLoansByStudent(studentId) > 0) {
            throw new BusinessRuleException("Cet etudiant a des emprunts associes et ne peut pas etre supprime.");
        }
        return studentDao.delete(studentId);
    }

    public Optional<Student> findById(Integer studentId) {
        if (studentId == null) {
            return Optional.empty();
        }
        return studentDao.findById(studentId);
    }

    public Optional<Student> findByStudentNumber(String studentNumber) {
        if (studentNumber == null || studentNumber.isBlank()) {
            throw new BusinessRuleException("Le numero etudiant est obligatoire.");
        }
        return studentDao.findByStudentNumber(studentNumber.trim());
    }

    public Optional<Student> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new BusinessRuleException("L'adresse e-mail est obligatoire.");
        }
        return studentDao.findByEmail(email.trim());
    }

    public List<Student> searchByName(String name) {
        if (name == null || name.isBlank()) {
            throw new BusinessRuleException("Le nom a rechercher est obligatoire.");
        }
        return studentDao.searchByName(name.trim());
    }

    public List<StudentDao.LoanHistory> findLoanHistory(Integer studentId) {
        if (findById(studentId).isEmpty()) {
            throw new BusinessRuleException("Cet etudiant n'existe pas.");
        }
        return studentDao.findLoanHistory(studentId);
    }

    public List<Student> findAll() {
        return studentDao.findAll();
    }

    public int countLoansByStudent(Integer studentId) {
        return studentDao.countLoansByStudent(studentId);
    }

    private void checkUniqueFields(Student student) {
        Optional<Student> studentWithNumber = studentDao.findByStudentNumber(student.getStudentNumber());
        if (studentWithNumber.isPresent()
                && !Objects.equals(studentWithNumber.get().getId(), student.getId())) {
            throw new BusinessRuleException("Ce numero etudiant est deja utilise.");
        }

        Optional<Student> studentWithEmail = studentDao.findByEmail(student.getEmail());
        if (studentWithEmail.isPresent()
                && !Objects.equals(studentWithEmail.get().getId(), student.getId())) {
            throw new BusinessRuleException("Cette adresse e-mail est deja utilisee.");
        }
    }

    private void normalizeAndValidate(Student student) {
        if (student == null) {
            throw new BusinessRuleException("Les informations de l'etudiant sont obligatoires.");
        }

        student.setStudentNumber(required(student.getStudentNumber(), "Le numero etudiant"));
        student.setLastName(required(student.getLastName(), "Le nom"));
        student.setFirstName(required(student.getFirstName(), "Le prenom"));
        student.setEmail(required(student.getEmail(), "L'adresse e-mail").toLowerCase());

        if (!student.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new BusinessRuleException("L'adresse e-mail n'est pas valide.");
        }

        String program = student.getProgram();
        student.setProgram(program == null || program.isBlank() ? null : program.trim());

        String level = student.getLevel();
        if (level != null && !level.isBlank()) {
            level = level.trim().toUpperCase(Locale.ROOT);
            if (!ALLOWED_LEVELS.contains(level)) {
                throw new BusinessRuleException("Le niveau doit etre L1, L2, L3, M1 ou M2.");
            }
            student.setLevel(level);
        } else {
            student.setLevel(null);
        }
    }

    private String required(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException(label + " est obligatoire.");
        }
        return value.trim();
    }
}
