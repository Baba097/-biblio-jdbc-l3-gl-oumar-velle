package sn.isi.biblio.service;

import sn.isi.biblio.dao.book.BookDao;
import sn.isi.biblio.dao.book.BookDaoImpl;
import sn.isi.biblio.exceptions.BusinessRuleException;
import sn.isi.biblio.model.Book;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public class BookService {

    private final BookDaoImpl bookDao;

    public BookService(BookDaoImpl bookDao) {
        this.bookDao = bookDao;
    }

    public Book save(Book book) {
        normalizeAndValidate(book);
        checkUniqueIsbn(book);
        book.setAvailableCopies(book.getTotalCopies());
        return bookDao.save(book);
    }

    public boolean update(Book book) {
        normalizeAndValidate(book);
        if (book.getId() == null || findById(book.getId()).isEmpty()) {
            throw new BusinessRuleException("Ce livre n'existe pas.");
        }
        checkUniqueIsbn(book);

        int borrowedCopies = bookDao.countActiveLoansByBook(book.getId());
        if (book.getTotalCopies() < borrowedCopies) {
            throw new BusinessRuleException(
                    "Le nombre total d'exemplaires ne peut pas etre inferieur aux emprunts en cours.");
        }
        book.setAvailableCopies(book.getTotalCopies() - borrowedCopies);
        return bookDao.update(book);
    }

    public boolean delete(Integer bookId) {
        if (bookId == null || findById(bookId).isEmpty()) {
            throw new BusinessRuleException("Ce livre n'existe pas.");
        }
        if (bookDao.countLoansByBook(bookId) > 0) {
            throw new BusinessRuleException(
                    "Ce livre est reference par des emprunts et ne peut pas etre supprime.");
        }
        return bookDao.delete(bookId);
    }

    public Optional<Book> findById(Integer bookId) {
        if (bookId == null) {
            return Optional.empty();
        }
        return bookDao.findById(bookId);
    }

    public List<Book> findAll() {
        return bookDao.findAll();
    }

    public List<Book> searchByTitle(String title) {
        return bookDao.searchByTitle(requiredSearchValue(title, "Le titre"));
    }

    public List<Book> searchByIsbn(String isbn) {
        return bookDao.searchByIsbn(requiredSearchValue(isbn, "L'ISBN"));
    }

    public List<Book> searchByAuthor(String authorName) {
        return bookDao.searchByAuthor(requiredSearchValue(authorName, "Le nom de l'auteur"));
    }

    public List<Book> searchByCategory(String categoryLabel) {
        return bookDao.searchByCategory(requiredSearchValue(categoryLabel, "La categorie"));
    }

    public List<BookDao.BorrowedBook> topBorrowedBooks(int limit) {
        if (limit <= 0) {
            throw new BusinessRuleException("Le nombre de resultats doit etre superieur a zero.");
        }
        return bookDao.topBorrowedBooks(limit);
    }

    private void checkUniqueIsbn(Book book) {
        boolean duplicate = bookDao.searchByIsbn(book.getIsbn()).stream()
                .anyMatch(existing -> !Objects.equals(existing.getId(), book.getId()));
        if (duplicate) {
            throw new BusinessRuleException("Cet ISBN est deja utilise par un autre livre.");
        }
    }

    private void normalizeAndValidate(Book book) {
        if (book == null) {
            throw new BusinessRuleException("Les informations du livre sont obligatoires.");
        }

        String isbn = required(book.getIsbn(), "L'ISBN");
        if (isbn.length() > 17) {
            throw new BusinessRuleException("L'ISBN ne doit pas depasser 17 caracteres.");
        }
        book.setIsbn(isbn.toUpperCase(Locale.ROOT));

        String title = required(book.getTitle(), "Le titre");
        if (title.length() > 255) {
            throw new BusinessRuleException("Le titre ne doit pas depasser 255 caracteres.");
        }
        book.setTitle(title);

        if (book.getPublicationYear() < 0) {
            throw new BusinessRuleException("L'annee de publication ne peut pas etre negative.");
        }
        if (book.getPageCount() < 0) {
            throw new BusinessRuleException("Le nombre de pages ne peut pas etre negatif.");
        }
        if (book.getTotalCopies() < 0) {
            throw new BusinessRuleException("Le nombre total d'exemplaires ne peut pas etre negatif.");
        }

        String publisher = book.getPublisher();
        publisher = publisher == null || publisher.isBlank() ? null : publisher.trim();
        if (publisher != null && publisher.length() > 150) {
            throw new BusinessRuleException("Le nom de l'editeur ne doit pas depasser 150 caracteres.");
        }
        book.setPublisher(publisher);

        if (book.getCategory() == null || book.getCategory().getId() == null) {
            throw new BusinessRuleException("Une categorie valide doit etre choisie.");
        }
        if (book.getAuthor() == null || book.getAuthor().getId() == null) {
            throw new BusinessRuleException("Un auteur valide doit etre choisi.");
        }
    }

    private String requiredSearchValue(String value, String label) {
        return required(value, label + " a rechercher");
    }

    private String required(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException(label + " est obligatoire.");
        }
        return value.trim();
    }
}
