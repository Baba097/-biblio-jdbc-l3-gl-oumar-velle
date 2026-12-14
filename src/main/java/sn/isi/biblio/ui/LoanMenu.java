package sn.isi.biblio.ui;

import sn.isi.biblio.exceptions.BusinessRuleException;
import sn.isi.biblio.exceptions.DaoException;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.service.LoanService;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Scanner;

public class LoanMenu {

    private final LoanService loanService;
    private final Scanner scanner;

    public LoanMenu(LoanService loanService, Scanner scanner) {
        this.loanService = loanService;
        this.scanner = scanner;
    }

    public void afficherMenu() {
        boolean retour = false;
        while (!retour) {
            System.out.println("\n=== MODULE : EMPRUNTS ===");
            System.out.println("1. Enregistrer un emprunt");
            System.out.println("2. Enregistrer un retour");
            System.out.println("3. Lister les emprunts en cours");
            System.out.println("4. Lister les emprunts en retard");
            System.out.println("5. Historique d'un etudiant");
            System.out.println("0. Retour au menu principal");
            System.out.print("Votre choix : ");

            String choix = scanner.nextLine().trim();
            try {
                switch (choix) {
                    case "1" -> enregistrerEmprunt();
                    case "2" -> enregistrerRetour();
                    case "3" -> afficherEmprunts(loanService.findActiveLoans(), false);
                    case "4" -> afficherEmprunts(loanService.findOverdueLoans(), true);
                    case "5" -> afficherHistoriqueEtudiant();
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

    private void enregistrerEmprunt() {
        int studentId = lireEntier("ID de l'etudiant : ");
        int bookId = lireEntier("ID du livre : ");
        Loan loan = loanService.borrowBook(studentId, bookId);
        System.out.println("Emprunt enregistre. Date de retour prevue : " + loan.getDueDate());
        afficherEmprunt(loan, false);
    }

    private void enregistrerRetour() {
        int loanId = lireEntier("ID de l'emprunt a retourner : ");
        Loan loan = loanService.returnBook(loanId);
        System.out.println("Retour enregistre. Penalite : " + loan.getPenalty() + " FCFA.");
        afficherEmprunt(loan, false);
    }

    private void afficherHistoriqueEtudiant() {
        int studentId = lireEntier("ID de l'etudiant : ");
        afficherEmprunts(loanService.findByStudentId(studentId), false);
    }

    private void afficherEmprunts(List<Loan> loans, boolean overdueList) {
        if (loans.isEmpty()) {
            System.out.println(overdueList ? "Aucun emprunt en retard." : "Aucun emprunt trouve.");
            return;
        }
        for (Loan loan : loans) {
            afficherEmprunt(loan, overdueList);
        }
    }

    private void afficherEmprunt(Loan loan, boolean showDaysOverdue) {
        String returnDate = loan.getReturnDate() == null ? "-" : loan.getReturnDate().toString();
        System.out.printf("Emprunt #%d | Etudiant: %s %s (%s) | Livre: %s [%s] "
                        + "| Emprunte le: %s | Retour prevu: %s | Retour effectif: %s | Penalite: %d FCFA",
                loan.getId(), loan.getStudent().getFirstName(), loan.getStudent().getLastName(),
                loan.getStudent().getStudentNumber(), loan.getBook().getTitle(), loan.getBook().getIsbn(),
                loan.getLoanDate(), loan.getDueDate(), returnDate, loan.getPenalty());

        if (showDaysOverdue) {
            long days = Math.max(0, ChronoUnit.DAYS.between(loan.getDueDate(), LocalDate.now()));
            System.out.printf(" | Jours de retard: %d", days);
        }
        System.out.println();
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
