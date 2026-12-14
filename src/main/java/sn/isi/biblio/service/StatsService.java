package sn.isi.biblio.service;

import sn.isi.biblio.dao.Statistique.StatsDao;
import sn.isi.biblio.dao.Statistique.StatsDaoImpl;
import sn.isi.biblio.exceptions.BusinessRuleException;

import java.math.BigDecimal;
import java.util.List;

public class StatsService {

    private final StatsDaoImpl statsDao;

    public StatsService(StatsDaoImpl statsDao) {
        this.statsDao = statsDao;
    }

    public List<StatsDao.LabelTotal> topBorrowedBooks(int limit) {
        validateLimit(limit);
        return statsDao.topBorrowedBooks(limit);
    }

    public List<StatsDao.LabelTotal> loansByCategory() {
        return statsDao.loansByCategory();
    }

    public List<StatsDao.LabelTotal> topStudents(int limit) {
        validateLimit(limit);
        return statsDao.topStudents(limit);
    }

    public BigDecimal occupancyRate() {
        return statsDao.occupancyRate();
    }

    private void validateLimit(int limit) {
        if (limit < 1) {
            throw new BusinessRuleException("Le nombre de resultats doit etre superieur a zero.");
        }
    }
}
