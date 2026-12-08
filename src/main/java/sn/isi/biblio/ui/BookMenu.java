package sn.isi.biblio.ui;

import sn.isi.biblio.dao.book.BookDao;
import sn.isi.biblio.exceptions.BusinessRuleException;
import sn.isi.biblio.exceptions.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.service.AuthorService;
import sn.isi.biblio.service.BookService;
import sn.isi.biblio.service.CategoryService;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class BookMenu {

    private final BookService bookService;
    private final AuthorService authorService;
    private final CategoryService categoryService;
    private final Scanner scanner;

    public BookMenu(BookService bookService, AuthorService authorService,
                    CategoryService categoryService, Scanner scanner) {
        this.bookService = bookService;
        this.authorService = authorService;
        this.categoryService = categoryService;
        this.scanner = scanner;
    }

    public void afficherMenu() {
        boolean retour = false;
        while (!retour) {
            System.out.println("\n=== MODULE : LIVRES ===");
            System.out.println("1. Ajouter un livre");
            System.out.println("2. Lister les livres");
            System.out.println("3. Modifier un livre");
            System.out.println("4. Supprimer un livre");
            System.out.println("5. Rechercher un livre");
            System.out.println("6. Top 5 des livres les plus empruntes");
            System.out.println("0. Retour au menu principal");
            System.out.print("Votre choix : ");

            String choix = scanner.nextLine().trim();
            try {
                switch (choix) {
                    case "1" -> ajouterLivre();
                    case "2" -> listerLivres();
                    case "3" -> modifierLivre();
                    case "4" -> supprimerLivre();
                    case "5" -> rechercherLivre();
                    case "6" -> afficherTopLivresEmpruntes();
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

    private void ajouterLivre() {
        Book book = bookService.save(lireInformations(null));
        System.out.println("Livre ajoute avec succes : " + book);
    }

    private void listerLivres() {
        afficherLivres(bookService.findAll());
    }

    private void modifierLivre() {
        int bookId = lireEntier("ID du livre a modifier : ");
        if (bookService.findById(bookId).isEmpty()) {
            throw new BusinessRuleException("Ce livre n'existe pas.");
        }
        Book book = lireInformations(bookId);
        if (bookService.update(book)) {
            System.out.println("Livre modifie avec succes.");
        } else {
            System.out.println("Aucune modification effectuee.");
        }
    }

    private void supprimerLivre() {
        int bookId = lireEntier("ID du livre a supprimer : ");
        if (bookService.delete(bookId)) {
            System.out.println("Livre supprime avec succes.");
        } else {
            System.out.println("Livre introuvable.");
        }
    }

    public void rechercherLivre() {
        int choix = lireEntier("""
                --- RECHERCHE ---
                1. Par identifiant
                2. Par ISBN
                3. Par titre
                4. Par auteur
                5. Par categorie
                Votre choix :\s""");

        switch (choix) {
            case 1 -> {
                Optional<Book> book = bookService.findById(lireEntier("ID du livre : "));
                if (book.isPresent()) {
                    System.out.println("Livre trouve :");
                    afficherLivre(book.get());
                } else {
                    System.out.println("Livre introuvable.");
                }
            }
            case 2 -> {
                System.out.print("ISBN : ");
                afficherLivres(bookService.searchByIsbn(scanner.nextLine()));
            }
            case 3 -> {
                System.out.print("Titre ou partie du titre : ");
                afficherLivres(bookService.searchByTitle(scanner.nextLine()));
            }
            case 4 -> {
                System.out.print("Nom ou partie du nom de l'auteur : ");
                afficherLivres(bookService.searchByAuthor(scanner.nextLine()));
            }
            case 5 -> {
                System.out.print("Categorie ou partie du libelle : ");
                afficherLivres(bookService.searchByCategory(scanner.nextLine()));
            }
            default -> System.out.println("Critere de recherche invalide.");
        }
    }

    private void afficherTopLivresEmpruntes() {
        List<BookDao.BorrowedBook> ranking = bookService.topBorrowedBooks(5);
        if (ranking.isEmpty()) {
            System.out.println("Aucun emprunt enregistre.");
            return;
        }

        System.out.println("\n--- Les 5 livres les plus empruntes ---");
        int rang = 1;
        for (BookDao.BorrowedBook item : ranking) {
            System.out.printf("%d. %-50s | Emprunts : %d%n", rang++, item.label(), item.total());
        }
    }

    private void afficherLivres(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("Aucun livre trouve.");
            return;
        }
        for (Book book : books) {
            afficherLivre(book);
        }
    }

    private void afficherLivre(Book book) {
        String year = book.getPublicationYear() > 0 ? String.valueOf(book.getPublicationYear()) : "-";
        String pages = book.getPageCount() > 0 ? String.valueOf(book.getPageCount()) : "-";
        String publisher = book.getPublisher() == null ? "-" : book.getPublisher();
        System.out.printf("ID: %d | ISBN: %s | Titre: %s | Annee: %s | Editeur: %s | Pages: %s "
                        + "| Exemplaires: %d/%d disponibles | Categorie: %s | Auteur: %s %s%n",
                book.getId(), book.getIsbn(), book.getTitle(), year, publisher, pages,
                book.getAvailableCopies(), book.getTotalCopies(), book.getCategory().getLabel(),
                book.getAuthor().getFirstName(), book.getAuthor().getLastName());
    }

    private Book lireInformations(Integer id) {
        System.out.print("ISBN : ");
        String isbn = scanner.nextLine();
        System.out.print("Titre : ");
        String title = scanner.nextLine();
        int publicationYear = lireEntierOptionnel("Annee de publication (vide si inconnue) : ");
        System.out.print("Editeur (vide si inconnu) : ");
        String publisher = scanner.nextLine();
        int pageCount = lireEntierOptionnel("Nombre de pages (vide si inconnu) : ");
        int totalCopies = lireEntier("Nombre total d'exemplaires : ");

        int categoryId = lireEntier("ID de la categorie : ");
        Category category = categoryService.findById(categoryId)
                .orElseThrow(() -> new BusinessRuleException("Cette categorie n'existe pas."));

        int authorId = lireEntier("ID de l'auteur : ");
        Author author = authorService.findById(authorId)
                .orElseThrow(() -> new BusinessRuleException("Cet auteur n'existe pas."));

        // A la creation tous les exemplaires sont disponibles; le service recalcule ce chiffre en modification.
        return new Book(id, isbn, title, publicationYear, publisher, pageCount,
                totalCopies, totalCopies, category, author);
    }

    private int lireEntierOptionnel(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (value.isEmpty()) {
                return 0;
            }
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Saisissez un entier ou laissez le champ vide.");
            }
        }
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
