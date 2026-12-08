package sn.isi.biblio.service;

import sn.isi.biblio.dao.category.CategoryDaoImpl;
import sn.isi.biblio.exceptions.BusinessRuleException;
import sn.isi.biblio.model.Category;

import java.util.List;
import java.util.Optional;

public class CategoryService {
    CategoryDaoImpl categoryDaoImpl;

    //CONSTRUCTEUR
    public CategoryService(CategoryDaoImpl categoryDaoImpl) {
        this.categoryDaoImpl = categoryDaoImpl;
    }

    private String validateAndNormalizeLabel(String label) {
        if (label == null || label.isBlank()) {
            throw new BusinessRuleException("Le libellé" + " est obligatoire.");
        }
        return label.trim();
    }

    public Category save(String label) {
        label = validateAndNormalizeLabel(label);
        Category category = new Category(null, label);
        return categoryDaoImpl.save(category);
    }

    public boolean update(Category category) {
        Optional<Category> categoryFindLabel = findByLabel(category.getLabel());
        if (categoryFindLabel.isPresent()) {
            throw new BusinessRuleException("Ce libellé existe déjà");
        }
        Optional<Category> categoryFind = findById(category.getId());
        if (categoryFind.isEmpty()) {
            throw new BusinessRuleException("Cette catégorie n'existe pas");
        }
        return categoryDaoImpl.update(category);
    }


    public boolean delete(Integer categoryId) {
        Optional<Category> categoryFind = findById(categoryId);
        if (categoryFind.isEmpty()) {
            throw new BusinessRuleException("Cette catégorie n'existe pas");
        }

        if (countBooksByCategory(categoryId) > 0) {
            throw new BusinessRuleException("Cette catégorie contient des livres");
        }
        return categoryDaoImpl.delete(categoryId);
    }


    public Optional<Category> findById(Integer categoryId) {
        if(categoryId == null){
            throw new BusinessRuleException("L'id est obligatoire");
        }
        return categoryDaoImpl.findById(categoryId);
    }


    public Optional<Category> findByLabel(String categoryLabel) {
        categoryLabel = validateAndNormalizeLabel(categoryLabel);
        return categoryDaoImpl.findByLabel(categoryLabel);
    }


    public List<Category> findAll() {
        return categoryDaoImpl.findAll();
    }


    public int countBooksByCategory(Integer categoryId) {
        if(categoryId == null){
            throw new BusinessRuleException("L'id est obligatoire");
        }
        return categoryDaoImpl.countBooksByCategory(categoryId);
    }

}
