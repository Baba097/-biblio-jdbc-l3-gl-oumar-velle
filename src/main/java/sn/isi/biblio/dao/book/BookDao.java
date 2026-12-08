package sn.isi.biblio.dao.book;

import sn.isi.biblio.dao.GenericDao;
import sn.isi.biblio.model.Book;

import java.util.List;

public interface BookDao extends GenericDao<Book, Integer> {
    List<Book> searchByTitle(String title);

    List<Book> searchByIsbn(String isbn);

    List<Book> searchByAuthor(String authorName);

    List<Book> searchByCategory(String categoryLabel);

    int countLoansByBook(Integer bookId);

    int countActiveLoansByBook(Integer bookId);

    List<BorrowedBook> topBorrowedBooks(int limit);

    // Colonnes label et total conformes au résultat demandé pour le classement.
    record BorrowedBook(String label, int total) {
    }
}
