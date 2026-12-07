package sn.isi.biblio.ui;


import sn.isi.biblio.exceptions.BusinessRuleException;
import sn.isi.biblio.exceptions.DaoException;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.service.CategoryService;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class CategoryMenu {

    private final CategoryService categoryService;
    private final Scanner scanner;

    public CategoryMenu(CategoryService categoryService, Scanner scanner) {
        this.categoryService = categoryService;
        this.scanner = scanner;
    }

    public void afficherMenu() {
        boolean retour = false;

        while (!retour) {
            System.out.println("\n=== MODULE 1 : CATEGORIES ===");
            System.out.println("1. Ajouter une categorie");
            System.out.println("2. Lister toutes les categories");
            System.out.println("3. Modifier une categorie");
            System.out.println("4. Supprimer une categorie");
            System.out.println("5. Rechercher une categorie");
            System.out.println("0. Retour au menu principal");
            System.out.print("Votre choix : ");

            String choix = scanner.nextLine().trim();

            try {
                switch (choix) {
                    case "1" -> ajouterCategorie();
                    case "2" -> listerCategories();
                    case "3" -> modifierCategorie();
                    case "4" -> supprimerCategorie();
                    case "5" -> rechercherCategorie();
                    case "0" -> retour = true;
                    default -> System.out.println("Choix invalide. Veuillez reessayer.");
                }
            } catch (BusinessRuleException e) {
                System.out.println("[Regle metier] : " + e.getMessage());
            } catch (DaoException e) {
                System.out.println("[Erreur base de données] : " + e.getMessage());
            }
        }
    }


    private void ajouterCategorie() {
        System.out.print("Libelle de la categorie : ");
        String label = scanner.nextLine();

        Category categoryCreated = categoryService.save(label);
        System.out.print("Catégorie ajoutée avec succès ");
        System.out.println(categoryCreated);
    }

    private void listerCategories() {
        List<Category> categories = categoryService.findAll();

        if (categories.isEmpty()) {
            System.out.println("Aucune categorie enregistrée.");
            return;
        }

        System.out.println("\n--- Liste des categories ---");
        for (Category c : categories) {
            int nbLivres = categoryService.countBooksByCategory(c.getId());
            System.out.printf("ID: %d | Libelle: %-30s | Nombres de Livres: %d%n",
                    c.getId(), c.getLabel(), nbLivres);
        }
    }

    private void modifierCategorie() {
        int id = lireEntier("ID de la catégorie a modifier : ");

        System.out.print("Nouveau libellé : ");
        String newLabel = scanner.nextLine();

        categoryService.update(new Category(id, newLabel));
        System.out.println("Catégorie mise a jour avec succès.");
    }

    private void supprimerCategorie() {
        int id = lireEntier("ID de la categorie a supprimer : ");
        categoryService.delete(id);
        System.out.println("Categorie supprimée avec succes.");
    }

    private void rechercherCategorie() {
        Optional<Category> category;

        int choix = lireEntier("""
                --- RECHERCHE ---
                1. Rechercher par ID
                2. Rechercher par Libellé
                Votre choix :\s""");

        if (choix == 1){
            int id = lireEntier("ID de la categorie a rechercher : ");
            category = categoryService.findById(id);
        } else {
            System.out.print("Libellé de la categorie a rechercher : ");
            String label = scanner.nextLine();
            category = categoryService.findByLabel(label);
        }

        if (category.isPresent()){
            System.out.println("Categorie trouvé : " + category.get());
        } else {
            System.out.println("Categorie non trouvé");
        }
    }

    private int lireEntier(String prompt) {
        while (true) {
            System.out.print(prompt);
            String saisie = scanner.nextLine().trim();
            try {
                return Integer.parseInt(saisie);
            } catch (NumberFormatException e) {
                System.out.println("Veuillez saisir un nombre entier valide.");
            }
        }
    }
}
