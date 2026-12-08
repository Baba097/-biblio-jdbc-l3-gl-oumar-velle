package sn.isi.biblio.dao.book;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exceptions.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDaoImpl implements BookDao {

    private static final String SELECT_QUERY = """
            SELECT b.id AS book_id, b.isbn, b.title, b.publication_year, b.publisher,
                   b.page_count, b.total_copies, b.available_copies,
                   c.id AS category_id, c.label AS category_label,
                   a.id AS author_id, a.last_name AS author_last_name,
                   a.first_name AS author_first_name, a.nationality AS author_nationality
            FROM book b
            JOIN category c ON c.id = b.category_id
            JOIN author a ON a.id = b.author_id
            """;

    @Override
    public Book save(Book book) {
        String sql = "INSERT INTO book (isbn, title, publication_year, publisher, page_count, "
                + "total_copies, available_copies, category_id, author_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindBook(ps, book);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    book.setId(keys.getInt(1));
                }
            }
            return book;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de l'enregistrement du livre.", e);
        }
    }

    @Override
    public boolean update(Book book) {
        String sql = "UPDATE book SET isbn = ?, title = ?, publication_year = ?, publisher = ?, "
                + "page_count = ?, total_copies = ?, available_copies = ?, category_id = ?, author_id = ? "
                + "WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            bindBook(ps, book);
            ps.setInt(10, book.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la modification du livre.", e);
        }
    }

    @Override
    public boolean delete(Integer bookId) {
        String sql = "DELETE FROM book WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la suppression du livre.", e);
        }
    }

    @Override
    public Optional<Book> findById(Integer bookId) {
        String sql = SELECT_QUERY + " WHERE b.id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche du livre par son identifiant.", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Book> findAll() {
        return executeBookQuery(SELECT_QUERY + " ORDER BY b.title");
    }

    @Override
    public List<Book> searchByTitle(String title) {
        String sql = SELECT_QUERY + " WHERE LOWER(b.title) LIKE LOWER(?) ORDER BY b.title";
        return executeBookQuery(sql, "%" + title.trim() + "%");
    }

    @Override
    public List<Book> searchByIsbn(String isbn) {
        String sql = SELECT_QUERY + " WHERE LOWER(b.isbn) = LOWER(?) ORDER BY b.title";
        return executeBookQuery(sql, isbn.trim());
    }

    @Override
    public List<Book> searchByAuthor(String authorName) {
        String sql = SELECT_QUERY
                + " WHERE LOWER(a.last_name) LIKE LOWER(?) OR LOWER(a.first_name) LIKE LOWER(?) "
                + "OR LOWER(CONCAT(a.first_name, ' ', a.last_name)) LIKE LOWER(?) "
                + "OR LOWER(CONCAT(a.last_name, ' ', a.first_name)) LIKE LOWER(?) "
                + "ORDER BY b.title";
        String pattern = "%" + authorName.trim() + "%";
        return executeBookQuery(sql, pattern, pattern, pattern, pattern);
    }

    @Override
    public List<Book> searchByCategory(String categoryLabel) {
        String sql = SELECT_QUERY + " WHERE LOWER(c.label) LIKE LOWER(?) ORDER BY b.title";
        return executeBookQuery(sql, "%" + categoryLabel.trim() + "%");
    }

    @Override
    public int countLoansByBook(Integer bookId) {
        return count("SELECT COUNT(*) FROM loan WHERE book_id = ?", bookId);
    }

    @Override
    public int countActiveLoansByBook(Integer bookId) {
        return count("SELECT COUNT(*) FROM loan WHERE book_id = ? AND return_date IS NULL", bookId);
    }

    @Override
    public List<BorrowedBook> topBorrowedBooks(int limit) {
        String sql = "SELECT b.title AS label, COUNT(l.id) AS total "
                + "FROM book b JOIN loan l ON l.book_id = b.id "
                + "GROUP BY b.id, b.title ORDER BY total DESC, b.title LIMIT ?";
        List<BorrowedBook> books = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(new BorrowedBook(rs.getString("label"), rs.getInt("total")));
                }
            }
            return books;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors du calcul du classement des livres empruntes.", e);
        }
    }

    private List<Book> executeBookQuery(String sql, String... parameters) {
        List<Book> books = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) {
                ps.setString(i + 1, parameters[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(mapRow(rs));
                }
            }
            return books;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche des livres.", e);
        }
    }

    private int count(String sql, Integer bookId) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors du comptage des emprunts du livre.", e);
        }
    }

    private void bindBook(PreparedStatement ps, Book book) throws SQLException {
        ps.setString(1, book.getIsbn());
        ps.setString(2, book.getTitle());
        if (book.getPublicationYear() > 0) {
            ps.setInt(3, book.getPublicationYear());
        } else {
            ps.setNull(3, Types.INTEGER);
        }
        ps.setString(4, book.getPublisher());
        if (book.getPageCount() > 0) {
            ps.setInt(5, book.getPageCount());
        } else {
            ps.setNull(5, Types.INTEGER);
        }
        ps.setInt(6, book.getTotalCopies());
        ps.setInt(7, book.getAvailableCopies());
        ps.setInt(8, book.getCategory().getId());
        ps.setInt(9, book.getAuthor().getId());
    }

    private Book mapRow(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setId(rs.getInt("book_id"));
        book.setIsbn(rs.getString("isbn"));
        book.setTitle(rs.getString("title"));
        book.setPublicationYear(rs.getInt("publication_year"));
        book.setPublisher(rs.getString("publisher"));
        book.setPageCount(rs.getInt("page_count"));
        book.setTotalCopies(rs.getInt("total_copies"));
        book.setAvailableCopies(rs.getInt("available_copies"));

        Category category = new Category(rs.getInt("category_id"), rs.getString("category_label"));
        Author author = new Author();
        author.setId(rs.getInt("author_id"));
        author.setLastName(rs.getString("author_last_name"));
        author.setFirstName(rs.getString("author_first_name"));
        author.setNationality(rs.getString("author_nationality"));

        book.setCategory(category);
        book.setAuthor(author);
        return book;
    }
}
