package sn.isi.biblio.dao.author;

import sn.isi.biblio.dao.GenericDao;
import sn.isi.biblio.model.Author;

import java.util.List;

public interface AuthorDao extends GenericDao<Author, Integer> {
    List<Author> searchByName(String name);
    List<Author> searchByNationality(String nationality);
    int countBooksByAuthor(Integer authorId);
}
