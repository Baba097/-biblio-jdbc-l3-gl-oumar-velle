-- ============================================================================
-- Jeu de données de test - BiblioJDBCL3 (sql/data.sql)
-- Compatible PostgreSQL 15+ et MySQL 8+
-- ============================================================================

-- ----------------------------------------------------------------------------
-- 1. Catégories (6 catégories, dont 'Histoire' sans livres pour test DELETE)
-- ----------------------------------------------------------------------------
INSERT INTO category (id, label) VALUES
    (1, 'Informatique & Programmation'),
    (2, 'Réseaux & Systèmes'),
    (3, 'Bases de données'),
    (4, 'Mathématiques & Algorithmique'),
    (5, 'Littérature'),
    (6, 'Histoire');

-- ----------------------------------------------------------------------------
-- 2. Auteurs (10 auteurs)
-- ----------------------------------------------------------------------------
INSERT INTO author (id, last_name, first_name, nationality) VALUES
    (1, 'Bloch', 'Joshua', 'Américaine'),
    (2, 'Martin', 'Robert C.', 'Américaine'),
    (3, 'Kurose', 'James F.', 'Américaine'),
    (4, 'Tanenbaum', 'Andrew S.', 'Néerlandaise'),
    (5, 'Date', 'Chris J.', 'Britannique'),
    (6, 'Cormen', 'Thomas H.', 'Américaine'),
    (7, 'Knuth', 'Donald E.', 'Américaine'),
    (8, 'Bâ', 'Mariama', 'Sénégalaise'),
    (9, 'Diop', 'Cheikh Anta', 'Sénégalaise'),
    (10, 'Camus', 'Albert', 'Française');

-- ----------------------------------------------------------------------------
-- 3. Livres (30 livres)
-- Note : available_copies tient compte des emprunts actifs (return_date IS NULL)
-- ----------------------------------------------------------------------------
INSERT INTO book (
    id, isbn, title, publication_year, publisher,
    page_count, total_copies, available_copies, category_id, author_id
) VALUES
      (1,  '978-0134685991', 'Effective Java', 2018, 'Addison-Wesley', 416, 5, 3, 1, 1),
      (2,  '978-0132350884', 'Clean Code', 2008, 'Prentice Hall', 464, 4, 3, 1, 2),
      (3,  '978-0134494166', 'Clean Architecture', 2017, 'Prentice Hall', 432, 3, 2, 1, 2),
      (4,  '978-0137081073', 'The Clean Coder', 2011, 'Prentice Hall', 256, 3, 3, 1, 2),
      (5,  '978-0136681557', 'Computer Networking: A Top-Down Approach', 2021, 'Pearson', 864, 4, 2, 2, 3),
      (6,  '978-0133591620', 'Modern Operating Systems', 2014, 'Pearson', 1136, 4, 3, 2, 4),
      (7,  '978-0132126953', 'Computer Networks', 2010, 'Prentice Hall', 960, 3, 2, 2, 4),
      (8,  '978-0321197849', 'An Introduction to Database Systems', 2003, 'Addison-Wesley', 983, 3, 2, 3, 5),
      (9,  '978-1491938676', 'SQL and Relational Theory', 2015, 'O''Reilly Media', 256, 2, 2, 3, 5),
      (10, '978-0262033848', 'Introduction to Algorithms', 2009, 'MIT Press', 1312, 5, 3, 4, 6),
      (11, '978-0201896831', 'The Art of Computer Programming Vol. 1', 1997, 'Addison-Wesley', 672, 2, 2, 4, 7),
      (12, '978-0201896848', 'The Art of Computer Programming Vol. 2', 1998, 'Addison-Wesley', 768, 2, 2, 4, 7),
      (13, '978-0201896855', 'The Art of Computer Programming Vol. 3', 1998, 'Addison-Wesley', 780, 2, 2, 4, 7),
      (14, '978-2841291562', 'Une si longue lettre', 1979, 'NEA', 131, 6, 4, 5, 8),
      (15, '978-2909270811', 'Le chant écarlate', 1981, 'NEA', 253, 3, 3, 5, 8),
      (16, '978-2708700399', 'Nations nègres et culture', 1955, 'Présence Africaine', 390, 4, 3, 5, 9),
      (17, '978-2708701099', 'Civilisation ou barbarie', 1980, 'Présence Africaine', 526, 3, 3, 5, 9),
      (18, '978-2070360024', 'L''Étranger', 1942, 'Gallimard', 186, 5, 4, 5, 10),
      (19, '978-2070360284', 'La Peste', 1947, 'Gallimard', 336, 4, 4, 5, 10),
      (20, '978-2070322831', 'Le Mythe de Sisyphe', 1942, 'Gallimard', 192, 2, 2, 5, 10),
      (21, '978-1617294945', 'Spring in Action', 2020, 'Manning', 520, 3, 3, 1, 1),
      (22, '978-1492078005', 'Designing Data-Intensive Applications', 2017, 'O''Reilly Media', 616, 4, 3, 3, 5),
      (23, '978-0134757599', 'Refactoring', 2018, 'Addison-Wesley', 448, 3, 3, 1, 2),
      (24, '978-0137081899', 'Clean Agile', 2020, 'Prentice Hall', 240, 2, 2, 1, 2),
      (25, '978-0132856430', 'TCP/IP Illustrated Vol. 1', 2011, 'Addison-Wesley', 1024, 2, 2, 2, 3),
      (26, '978-0131871690', 'Structured Computer Organization', 2012, 'Pearson', 800, 3, 3, 2, 4),
      (27, '978-0262533058', 'Algorithm Design Manual', 2020, 'Springer', 786, 3, 3, 4, 6),
      (28, '978-0321573513', 'Algorithms', 2011, 'Addison-Wesley', 976, 4, 4, 4, 6),
      (29, '978-0596009205', 'Head First Design Patterns', 2004, 'O''Reilly Media', 694, 3, 3, 1, 1),
      (30, '978-1491950357', 'Database Internals', 2019, 'O''Reilly Media', 375, 2, 2, 3, 5);

-- ----------------------------------------------------------------------------
-- 4. Étudiants (15 étudiants de L1 à M2)
-- ----------------------------------------------------------------------------
INSERT INTO student (
    id, student_number, last_name, first_name, email, program, level
) VALUES
      (1,  'ETU-2026-001', 'Ndiaye', 'Moussa', 'moussa.ndiaye@isi.sn', 'Génie Logiciel', 'L3'),
      (2,  'ETU-2026-002', 'Fall', 'Awa', 'awa.fall@isi.sn', 'Génie Logiciel', 'L3'),
      (3,  'ETU-2026-003', 'Sow', 'Oumar', 'oumar.sow@isi.sn', 'Réseaux et Systèmes', 'L3'),
      (4,  'ETU-2026-004', 'Diallo', 'Khady', 'khady.diallo@isi.sn', 'Systèmes d''Information', 'M1'),
      (5,  'ETU-2026-005', 'Ba', 'Ibrahima', 'ibrahima.ba@isi.sn', 'Génie Logiciel', 'L2'),
      (6,  'ETU-2026-006', 'Gueye', 'Fatou', 'fatou.gueye@isi.sn', 'Data Science', 'M2'),
      (7,  'ETU-2026-007', 'Cissé', 'Amadou', 'amadou.cisse@isi.sn', 'Génie Logiciel', 'L1'),
      (8,  'ETU-2026-008', 'Kane', 'Marième', 'marieme.kane@isi.sn', 'Réseaux et Systèmes', 'M1'),
      (9,  'ETU-2026-009', 'Sy', 'Cheikh', 'cheikh.sy@isi.sn', 'Génie Logiciel', 'L3'),
      (10, 'ETU-2026-010', 'Mbaye', 'Sokhna', 'sokhna.mbaye@isi.sn', 'Systèmes d''Information', 'L2'),
      (11, 'ETU-2026-011', 'Sarr', 'Modou', 'modou.sarr@isi.sn', 'Génie Logiciel', 'L3'),
      (12, 'ETU-2026-012', 'Touré', 'Aïssatou', 'aissatou.toure@isi.sn', 'Data Science', 'M1'),
      (13, 'ETU-2026-013', 'Faye', 'Bassirou', 'bassirou.faye@isi.sn', 'Réseaux et Systèmes', 'L2'),
      (14, 'ETU-2026-014', 'Diouf', 'Ndeye', 'ndeye.diouf@isi.sn', 'Génie Logiciel', 'M2'),
      (15, 'ETU-2026-015', 'Niang', 'Pape', 'pape.niang@isi.sn', 'Systèmes d''Information', 'L1');

-- ----------------------------------------------------------------------------
-- 5. Emprunts (22 emprunts : rendus, en cours valides, et en retard)
-- ----------------------------------------------------------------------------
INSERT INTO loan (
    id, student_id, book_id, loan_date, due_date, return_date, penalty
) VALUES
      -- Emprunts déjà rendus (historique + statistiques)
      (1,  1,  1,  CURRENT_DATE - INTERVAL '30 day', CURRENT_DATE - INTERVAL '16 day', CURRENT_DATE - INTERVAL '18 day', 0),
      (2,  1,  10, CURRENT_DATE - INTERVAL '25 day', CURRENT_DATE - INTERVAL '11 day', CURRENT_DATE - INTERVAL '12 day', 0),
      (3,  2,  14, CURRENT_DATE - INTERVAL '28 day', CURRENT_DATE - INTERVAL '14 day', CURRENT_DATE - INTERVAL '14 day', 0),
      (4,  3,  5,  CURRENT_DATE - INTERVAL '40 day', CURRENT_DATE - INTERVAL '26 day', CURRENT_DATE - INTERVAL '21 day', 500),
      (5,  4,  8,  CURRENT_DATE - INTERVAL '20 day', CURRENT_DATE - INTERVAL '6 day',  CURRENT_DATE - INTERVAL '7 day',  0),
      (6,  6,  10, CURRENT_DATE - INTERVAL '35 day', CURRENT_DATE - INTERVAL '21 day', CURRENT_DATE - INTERVAL '21 day', 0),
      (7,  6,  1,  CURRENT_DATE - INTERVAL '22 day', CURRENT_DATE - INTERVAL '8 day',  CURRENT_DATE - INTERVAL '8 day',  0),
      (8,  9,  2,  CURRENT_DATE - INTERVAL '18 day', CURRENT_DATE - INTERVAL '4 day',  CURRENT_DATE - INTERVAL '5 day',  0),
      (9,  11, 18, CURRENT_DATE - INTERVAL '24 day', CURRENT_DATE - INTERVAL '10 day', CURRENT_DATE - INTERVAL '10 day', 0),
      (10, 12, 16, CURRENT_DATE - INTERVAL '19 day', CURRENT_DATE - INTERVAL '5 day',  CURRENT_DATE - INTERVAL '5 day',  0),

      -- Emprunts EN COURS et DANS LES DÉLAIS (return_date IS NULL, due_date >= CURRENT_DATE)
      (11, 1,  2,  CURRENT_DATE - INTERVAL '4 day',  CURRENT_DATE + INTERVAL '10 day', NULL, 0),
      (12, 2,  1,  CURRENT_DATE - INTERVAL '3 day',  CURRENT_DATE + INTERVAL '11 day', NULL, 0),
      (13, 4,  14, CURRENT_DATE - INTERVAL '2 day',  CURRENT_DATE + INTERVAL '12 day', NULL, 0),
      (14, 6,  10, CURRENT_DATE - INTERVAL '5 day',  CURRENT_DATE + INTERVAL '9 day',  NULL, 0),
      (15, 7,  18, CURRENT_DATE - INTERVAL '1 day',  CURRENT_DATE + INTERVAL '13 day', NULL, 0),
      (16, 8,  6,  CURRENT_DATE - INTERVAL '6 day',  CURRENT_DATE + INTERVAL '8 day',  NULL, 0),
      (17, 14, 22, CURRENT_DATE - INTERVAL '2 day',  CURRENT_DATE + INTERVAL '12 day', NULL, 0),

      -- Emprunts EN RETARD (return_date IS NULL, due_date < CURRENT_DATE)
      -- Étudiant 3 : déjà en retard (doit bloquer un nouvel emprunt)
      (18, 3,  5,  CURRENT_DATE - INTERVAL '22 day', CURRENT_DATE - INTERVAL '8 day',  NULL, 0),
      -- Étudiant 5 : en retard de 5 jours
      (19, 5,  1,  CURRENT_DATE - INTERVAL '19 day', CURRENT_DATE - INTERVAL '5 day',  NULL, 0),
      (20, 5,  3,  CURRENT_DATE - INTERVAL '17 day', CURRENT_DATE - INTERVAL '3 day',  NULL, 0),
      -- Étudiant 10 : en retard de 4 jours
      (21, 10, 7,  CURRENT_DATE - INTERVAL '18 day', CURRENT_DATE - INTERVAL '4 day',  NULL, 0),
      -- Étudiant 11 : en retard de 2 jours
      (22, 11, 14, CURRENT_DATE - INTERVAL '16 day', CURRENT_DATE - INTERVAL '2 day',  NULL, 0);

-- ----------------------------------------------------------------------------
-- 6. Synchronisation des séquences (PostgreSQL) / AUTO_INCREMENT (MySQL)
-- Décommentez le bloc correspondant à votre SGBD après insertion avec IDs fixes
-- ----------------------------------------------------------------------------
-- [PostgreSQL]
SELECT setval(pg_get_serial_sequence('category', 'id'), COALESCE((SELECT MAX(id) FROM category), 1), true);
SELECT setval(pg_get_serial_sequence('author', 'id'), COALESCE((SELECT MAX(id) FROM author), 1), true);
SELECT setval(pg_get_serial_sequence('book', 'id'), COALESCE((SELECT MAX(id) FROM book), 1), true);
SELECT setval(pg_get_serial_sequence('student', 'id'), COALESCE((SELECT MAX(id) FROM student), 1), true);
SELECT setval(pg_get_serial_sequence('loan', 'id'), COALESCE((SELECT MAX(id) FROM loan), 1), true);

-- [MySQL 8+] (à exécuter à la place des SELECT setval(...) si vous êtes sous MySQL)
-- ALTER TABLE category AUTO_INCREMENT = 7;
-- ALTER TABLE author AUTO_INCREMENT = 11;
-- ALTER TABLE book AUTO_INCREMENT = 31;
-- ALTER TABLE student AUTO_INCREMENT = 16;
-- ALTER TABLE loan AUTO_INCREMENT = 23;

-- Pour réinitialiser la base de donnée :
-- TRUNCATE TABLE loan, book, student, author, category RESTART IDENTITY CASCADE;