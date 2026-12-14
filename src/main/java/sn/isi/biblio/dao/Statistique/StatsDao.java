package sn.isi.biblio.dao.Statistique;

import java.math.BigDecimal;
import java.util.List;

public interface StatsDao {
    List<LabelTotal> topBorrowedBooks(int limit);

    List<LabelTotal> loansByCategory();

    List<LabelTotal> topStudents(int limit);

    BigDecimal occupancyRate();

    record LabelTotal(String label, long total) {
    }
}
