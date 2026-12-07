package sn.isi.biblio.ui;

import sn.isi.biblio.dao.student.StudentDao;
import sn.isi.biblio.exceptions.BusinessRuleException;
import sn.isi.biblio.exceptions.DaoException;
import sn.isi.biblio.model.Student;
import sn.isi.biblio.service.StudentService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class StudentMenu {

    private final StudentService studentService;
    private final Scanner scanner;

    public StudentMenu(StudentService studentService, Scanner scanner) {
        this.studentService = studentService;
        this.scanner = scanner;
    }

    public void afficherMenu() {
        boolean retour = false;
        while (!retour) {
            System.out.println("\n=== MODULE : ETUDIANTS ===");
            System.out.println("1. Ajouter un etudiant");
            System.out.println("2. Lister les etudiants");
            System.out.println("3. Modifier un etudiant");
            System.out.println("4. Supprimer un etudiant");
            System.out.println("5. Rechercher un etudiant");
            System.out.println("6. Afficher l'historique des emprunts");
            System.out.println("0. Retour au menu principal");
            System.out.print("Votre choix : ");

            String choix = scanner.nextLine().trim();
            try {
                switch (choix) {
                    case "1" -> ajouterEtudiant();
                    case "2" -> listerEtudiants();
                    case "3" -> modifierEtudiant();
                    case "4" -> supprimerEtudiant();
                    case "5" -> rechercherEtudiant();
                    case "6" -> afficherHistoriqueEmprunts();
                    case "0" -> retour = true;
                    default -> System.out.println("Choix invalide. Veuillez reessayer.");
                }
            } catch (BusinessRuleException e) {
                System.out.println("[Regle metier] : " + e.getMessage());
            } catch (DaoException e) {
                System.out.println("[Erreur base de donnees] : " + e.getMessage());
            }
        }
    }

    private void ajouterEtudiant() {
        Student created = studentService.save(lireInformations(null));
        System.out.println("Etudiant ajoute avec succes : " + created);
    }

    private void listerEtudiants() {
        List<Student> students = studentService.findAll();
        if (students.isEmpty()) {
            System.out.println("Aucun etudiant enregistre.");
            return;
        }

        System.out.println("\n--- Liste des etudiants ---");
        for (Student student : students) {
            int loanCount = studentService.countLoansByStudent(student.getId());
            System.out.printf("ID: %d | Numero: %-13s | Nom: %-10s | Prenom: %-10s "
                            + "| E-mail: %-20s | Programme: %-10s | Niveau: %-2s | Emprunts: %d%n",
                    student.getId(), student.getStudentNumber(), student.getLastName(), student.getFirstName(),
                    student.getEmail(), student.getProgram() == null ? "-" : student.getProgram(),
                    student.getLevel() == null ? "-" : student.getLevel(), loanCount);
        }
    }

    private void modifierEtudiant() {
        int id = lireEntier("ID de l'etudiant a modifier : ");
        Student student = lireInformations(id);
        if (studentService.update(student)) {
            System.out.println("Etudiant mis a jour avec succes.");
        } else {
            System.out.println("Aucune modification effectuee.");
        }
    }

    private void supprimerEtudiant() {
        int id = lireEntier("ID de l'etudiant a supprimer : ");
        if (studentService.delete(id)) {
            System.out.println("Etudiant supprime avec succes.");
        } else {
            System.out.println("Etudiant introuvable.");
        }
    }

    private void rechercherEtudiant() {
        int choix = lireEntier("""
                --- RECHERCHE ---
                1. Par matricule
                2. Par nom
                3. Par adresse e-mail
                Votre choix :\s""");

        List<Student> matches;
        switch (choix) {
            case 1 -> {
                System.out.print("Matricule de l'etudiant : ");
                Optional<Student> student = studentService.findByStudentNumber(scanner.nextLine());
                if (student.isPresent()) {
                    System.out.println("Etudiant trouve : " + student.get());
                } else {
                    System.out.println("Etudiant introuvable.");
                }
                return;
            }
            case 2 -> {
                System.out.print("Nom ou partie du nom : ");
                matches = studentService.searchByName(scanner.nextLine());
            }
            case 3 -> {
                System.out.print("Adresse e-mail : ");
                Optional<Student> student = studentService.findByEmail(scanner.nextLine());
                if (student.isPresent()) {
                    System.out.println("Etudiant trouve : " + student.get());
                } else {
                    System.out.println("Etudiant introuvable.");
                }
                return;
            }
            default -> {
                System.out.println("Critere de recherche invalide.");
                return;
            }
        }

        if (matches.isEmpty()) {
            System.out.println("Aucun etudiant trouve.");
            return;
        }
        for (Student student : matches) {
            System.out.println(student);
        }
    }

    private void afficherHistoriqueEmprunts() {
        System.out.print("Matricule de l'etudiant : ");
        Optional<Student> student = studentService.findByStudentNumber(scanner.nextLine());
        if (student.isEmpty()) {
            System.out.println("Etudiant introuvable.");
            return;
        }

        List<StudentDao.LoanHistory> history = studentService.findLoanHistory(student.get().getId());
        if (history.isEmpty()) {
            System.out.println("Aucun emprunt enregistre pour cet etudiant.");
            return;
        }

        System.out.println("\n--- Historique des emprunts de "
                + student.get().getFirstName() + " " + student.get().getLastName() + " ---");
        LocalDate today = LocalDate.now();
        for (StudentDao.LoanHistory loan : history) {
            String status = loan.returnDate() != null ? "Rendu"
                    : loan.dueDate() != null && loan.dueDate().isBefore(today) ? "En retard" : "En cours";
            System.out.printf("Emprunt #%d | Livre: %s (%s) | Emprunte le: %s | Retour prevu: %s "
                            + "| Retour effectif: %s | Penalite: %d | Statut: %s%n",
                    loan.id(), loan.bookTitle(), loan.isbn(), loan.loanDate(), loan.dueDate(),
                    loan.returnDate() == null ? "-" : loan.returnDate(), loan.penalty(), status);
        }
    }

    private Student lireInformations(Integer id) {
        System.out.print("Numero etudiant : ");
        String studentNumber = scanner.nextLine();
        System.out.print("Nom : ");
        String lastName = scanner.nextLine();
        System.out.print("Prenom : ");
        String firstName = scanner.nextLine();
        System.out.print("Adresse e-mail : ");
        String email = scanner.nextLine();
        System.out.print("Programme (laisser vide si non renseigne) : ");
        String program = scanner.nextLine();
        System.out.print("Niveau (L1, L2, L3, M1, M2 ; laisser vide si non renseigne) : ");
        String level = scanner.nextLine();
        return new Student(id, studentNumber, lastName, firstName, email, program, level);
    }

    private int lireEntier(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Veuillez saisir un nombre entier valide.");
            }
        }
    }
}
