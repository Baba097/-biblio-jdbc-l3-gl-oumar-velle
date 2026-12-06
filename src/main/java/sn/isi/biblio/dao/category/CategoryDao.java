package sn.isi.biblio.dao.category;

import sn.isi.biblio.dao.GenericDao;
import sn.isi.biblio.model.Category;

import java.sql.Connection;
import java.util.Optional;


public interface CategoryDao extends GenericDao<Category, Integer> {
    Optional<Category> findByLabel(String label);
    int countBooksByCategory(Integer categoryId);
}
