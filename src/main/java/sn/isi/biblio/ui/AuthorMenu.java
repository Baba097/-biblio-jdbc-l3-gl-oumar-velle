package sn.isi.biblio.ui;

import sn.isi.biblio.exceptions.BusinessRuleException;
import sn.isi.biblio.exceptions.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.service.AuthorService;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class AuthorMenu {
    private final AuthorService authorService;
    private final Scanner scanner;

    public AuthorMenu(AuthorService authorService, Scanner scanner) {
        this.authorService = authorService;
        this.scanner = scanner;
    }

    public void afficherMenu() {
        boolean retour = false;
        while (!retour) {
            System.out.println("\n=== MODULE : AUTEURS ===");
            System.out.println("1. Ajouter un auteurs");
            System.out.println("2. Lister les auteurs");
            System.out.println("3. Modifier un auteurs");
            System.out.println("4. Supprimer un auteurs");
            System.out.println("5. Rechercher un auteurs");
            System.out.println("0. Retour au menu principal");
            System.out.print("Votre choix : ");

            String choix = scanner.nextLine().trim();
            try {
                switch (choix) {
                    case "1" -> ajouterAuteur();
                    case "2" -> listerAuteurs();
                    case "3" -> modifierAuteur();
                    case "4" -> supprimerAuteur();
                    case "5" -> rechercherAuteur();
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

    private void ajouterAuteur() {
        Author authorCreated = authorService.save(lireInformations(null));
        System.out.println("Auteur ajouté avec succes : " + authorCreated);
    }

    private void listerAuteurs() {
        List<Author> authors = authorService.findAll();
        if (authors.isEmpty()) {
            System.out.println("Aucun auteurs enregistrés.");
            return;
        }

        System.out.println("\n--- Liste des auteurs ---");
        for (Author author : authors) {
            int bookCount = authorService.countBooksByAuthor(author.getId());
            System.out.printf("ID: %-5d | Nom: %-10s | Prénom: %-15s | Nombre de livre: %-5d | Nationalité: %s%n",
                    author.getId(), author.getLastName(), author.getFirstName(), bookCount,
                    author.getNationality() == null ? "-" : author.getNationality());
        }
    }

    private void modifierAuteur() {
        int id = lireEntier("ID de l'auteur a modifier : ");
        Author author = lireInformations(id);
        if (authorService.update(author)) {
            System.out.println("Auteur mis a jour avec succes.");
        } else {
            System.out.println("Aucune modification n'a été effectuée.");
        }
    }

    private void supprimerAuteur() {
        int id = lireEntier("ID de l'auteur a supprimer : ");
        if (authorService.delete(id)) {
            System.out.println("Author supprimé avec succès.");
        } else {
            System.out.println("Auteur introuvable.");
        }
    }

    private void rechercherAuteur() {
        int choix = lireEntier("""
                --- RECHERCHE ---
                1. Par id
                2. Par nom
                3. Par nationalité
                Votre choix :\s""");

        List<Author> matches;
        switch (choix) {
            case 1 -> {
                Optional<Author> author = authorService.findById(lireEntier("Id : "));
                if (author.isPresent()) {
                    System.out.println("Auteur trouvé : " + author.get());
                } else {
                    System.out.println("Auteur introuvable.");
                }
                return;
            }
            case 2 -> {
                System.out.print("Nom ou partie du nom : ");
                matches = authorService.searchByName(scanner.nextLine());
            }
            case 3 -> {
                System.out.print("Nationalité : ");
                matches = authorService.searchByNationality(scanner.nextLine());
            }
            default -> {
                System.out.println("Critère de recherche invalide.");
                return;
            }
        }
        if (matches.isEmpty()) {
            System.out.println("Aucun auteurs trouvé.");
            return;
        }
        System.out.println("Auteur trouvé : ");
        for (Author auteurs : matches) {
            System.out.println(auteurs);
        }
    }


    private Author lireInformations(Integer id) {
        System.out.print("Nom : ");
        String lastName = scanner.nextLine();
        System.out.print("Prenom : ");
        String firstName = scanner.nextLine();
        System.out.print("Nationalité (laisser vide si non renseigné) : ");
        String nationality= scanner.nextLine();
        return new Author(id, lastName, firstName, nationality);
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
