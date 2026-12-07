package sn.isi.biblio.app;


import sn.isi.biblio.dao.category.CategoryDaoImpl;
import sn.isi.biblio.dao.student.StudentDaoImpl;
import sn.isi.biblio.service.CategoryService;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exceptions.BusinessRuleException;
import sn.isi.biblio.exceptions.DaoException;
import sn.isi.biblio.service.StudentService;
import sn.isi.biblio.ui.CategoryMenu;
import sn.isi.biblio.ui.StudentMenu;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

public class BiblioMain {
    static void main() {
        // Verification rapide de la connexion JDBC au démarrage
        try (Connection cnx = DatabaseConnection.getConnection()) {
            System.out.println("Connexion a la base de donnees etablie avec succes.");
        } catch (DaoException | SQLException e) {
            System.out.println("[Erreur base de donnees] Impossible de se connecter : " + e.getMessage());
            return;
        }

        //DAO
        CategoryDaoImpl categoryDao = new CategoryDaoImpl();
        StudentDaoImpl studentDao = new StudentDaoImpl();
        // AuthorDaoImpl authorDao = new AuthorDaoImpl();
        // BookDaoImpl bookDao = new bookDaoImpl();
        // LoanDaoImpl loanDao = new LoanDaoImpl();
        // StatsDaoImpl statsDao = new statsDaoImpl();

        //SERVICES
        CategoryService categoryService = new CategoryService(categoryDao);
         StudentService studentService = new StudentService(studentDao);
        // AuthorService authorService = new AuthorService();
        // BookService bookService = new BookService();
        // LoanService loanService = new LoanService();
        // StatsService statsService = new StatsService();

        try (Scanner scanner = new Scanner(System.in)) {
            CategoryMenu categoryMenu = new CategoryMenu(categoryService, scanner);
            StudentMenu studentMenu = new StudentMenu(studentService, scanner);

            boolean quitter = false;
            while (!quitter) {
                afficherMenuPrincipal();
                String choix = scanner.nextLine().trim();

                try {
                    switch (choix) {
                        case "1" -> categoryMenu.afficherMenu();
                        case "2" -> System.out.println("Module 2 (Auteurs) : a brancher.");
                        case "3" -> System.out.println("Module 3 (Livres) : a brancher.");
                        case "4" -> studentMenu.afficherMenu();
                        case "5" -> System.out.println("Module 5 (Emprunts) : a brancher.");
                        case "6" -> System.out.println("Module 6 (Statistiques) : a brancher.");
                        case "0" -> {
                            quitter = true;
                            System.out.println("Fermeture de BiblioJDBCL3. A bientot !");
                        }
                        default -> System.out.println("Choix invalide. Veuillez saisir un numero entre 0 et 6.");
                    }
                } catch (BusinessRuleException e) {
                    System.out.println("[Regle metier] " + e.getMessage());
                } catch (DaoException e) {
                    System.out.println("[Erreur base de donnees] " + e.getMessage());
                }
            }
        }
    }

    private static void afficherMenuPrincipal() {
        System.out.println("\n============================================");
        System.out.println(" BIENVENUE SUR BIBLIOJDBCL3 - MENU PRINCIPAL");
        System.out.println("============================================");
        System.out.println("1. Categories");
        System.out.println("2. Auteurs");
        System.out.println("3. Livres");
        System.out.println("4. Etudiants");
        System.out.println("5. Emprunts");
        System.out.println("6. Statistiques");
        System.out.println("0. Quitter");
        System.out.print("Votre choix : ");
    }
}

