package sn.isi.biblio.service;


import sn.isi.biblio.dao.author.AuthorDaoImpl;
import sn.isi.biblio.exceptions.BusinessRuleException;
import sn.isi.biblio.model.Author;

import java.util.List;
import java.util.Optional;

public class AuthorService {
    private final AuthorDaoImpl authorDao;

    public AuthorService(AuthorDaoImpl authorDao) {
        this.authorDao = authorDao;
    }

    public Author save(Author author) {
        normalizeAndValidate(author);
        return authorDao.save(author);
    }

    public boolean update(Author author) {
        normalizeAndValidate(author);
        if (author.getId() == null || findById(author.getId()).isEmpty()) {
            throw new BusinessRuleException("Cet auteur n'existe pas.");
        }
        return authorDao.update(author);
    }

    public boolean delete(Integer authorId) {
        if (authorId == null || findById(authorId).isEmpty()) {
            throw new BusinessRuleException("Cet auteur n'existe pas.");
        }

        if (countBooksByAuthor(authorId) > 0) {
            throw new BusinessRuleException("Impossible de supprimer cet auteur car il a des livres associés.");
        }

        return authorDao.delete(authorId);
    }

    public Optional<Author> findById(Integer authorId) {
        if (authorId == null) {
            return Optional.empty();
        }
        return authorDao.findById(authorId);
    }


    public List<Author> searchByName(String name) {
        if (name == null || name.isBlank()) {
            throw new BusinessRuleException("Le nom a rechercher est obligatoire.");
        }
        return authorDao.searchByName(name.trim());
    }

    public List<Author> searchByNationality(String nationality) {
        if (nationality == null || nationality.isBlank()) {
            throw new BusinessRuleException("La nationalité a rechercher est obligatoire.");
        }
        return authorDao.searchByNationality(nationality.trim());
    }

    public List<Author> findAll() {
        return authorDao.findAll();
    }

    public int countBooksByAuthor(Integer authorId) {
        return authorDao.countBooksByAuthor(authorId);
    }

    private void normalizeAndValidate(Author author) {
        if (author == null) {
            throw new BusinessRuleException("Les informations de l'auteur sont obligatoires.");
        }

        author.setLastName(required(author.getLastName(), "Le nom"));
        author.setFirstName(required(author.getFirstName(), "Le prenom"));
    }

    private String required(String value, String labelValue) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException(labelValue + " est obligatoire.");
        }
        return value.trim();
    }
}
