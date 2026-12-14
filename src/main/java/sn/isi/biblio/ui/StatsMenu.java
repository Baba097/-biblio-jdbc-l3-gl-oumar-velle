package sn.isi.biblio.ui;

import sn.isi.biblio.dao.Statistique.StatsDao;
import sn.isi.biblio.exceptions.DaoException;
import sn.isi.biblio.service.StatsService;

import java.text.DecimalFormat;
import java.util.List;
import java.util.Scanner;

public class StatsMenu {

    private final StatsService statsService;
    private final Scanner scanner;

    public StatsMenu(StatsService statsService, Scanner scanner) {
        this.statsService = statsService;
        this.scanner = scanner;
    }

    public void afficherMenu() {
        boolean retour = false;
        while (!retour) {
            System.out.println("\n=== MODULE : STATISTIQUES ===");
            System.out.println("1. Les 5 livres les plus empruntes");
            System.out.println("2. Nombre d'emprunts par categorie");
            System.out.println("3. Les 5 etudiants les plus actifs");
            System.out.println("4. Taux d'occupation du fonds");
            System.out.println("0. Retour au menu principal");
            System.out.print("Votre choix : ");

            String choix = scanner.nextLine().trim();
            try {
                switch (choix) {
                    case "1" -> afficherClassement(
                            "Top 5 des livres les plus empruntes", statsService.topBorrowedBooks(5));
                    case "2" -> afficherClassement(
                            "Nombre d'emprunts par categorie", statsService.loansByCategory());
                    case "3" -> afficherClassement(
                            "Top 5 des etudiants les plus actifs", statsService.topStudents(5));
                    case "4" -> afficherTauxOccupation();
                    case "0" -> retour = true;
                    default -> System.out.println("Choix invalide. Veuillez reessayer.");
                }
            } catch (DaoException e) {
                System.out.println("[Erreur base de donnees] : " + e.getMessage());
            }
        }
    }

    private void afficherClassement(String title, List<StatsDao.LabelTotal> rows) {
        System.out.println("\n--- " + title + " ---");
        if (rows.isEmpty()) {
            System.out.println("Aucune donnee a afficher.");
            return;
        }
        int rank = 1;
        for (StatsDao.LabelTotal row : rows) {
            System.out.printf("%d. %-42s | Total : %d%n", rank++, row.label(), row.total());
        }
    }

    private void afficherTauxOccupation() {
        DecimalFormat format = new DecimalFormat("0.0");
        System.out.println("\nTaux d'occupation du fonds : "
                + format.format(statsService.occupancyRate()) + " %");
    }
}
