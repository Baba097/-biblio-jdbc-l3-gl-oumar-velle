package sn.isi.biblio.app;

import sn.isi.biblio.dao.category.CategoryDaoImpl;
import sn.isi.biblio.service.CategoryService;

public class BiblioMain {
    static void main() {
        CategoryService categoryService = new CategoryService(new CategoryDaoImpl());
        System.out.println(categoryService.save("Politique"));
    }
}
