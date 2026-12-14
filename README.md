# BiblioJDBCL3

Application console Java/JDBC de gestion des livres, des etudiants et des emprunts d'une bibliotheque. La persistance utilise PostgreSQL et `PreparedStatement`, sans ORM.

## Prerequis

- JDK 25 (version configuree dans `pom.xml`)
- Maven
- Docker Desktop et Docker Compose, ou une instance PostgreSQL 15+

## Demarrer PostgreSQL avec Docker Compose

1. Copier `.env.example` vers `.env`.
2. Renseigner `POSTGRES_USERNAME` et `POSTGRES_PASSWORD` dans `.env`.
3. Demarrer la base :

   ```powershell
   docker compose up -d postgres
   ```

La base s'appelle `biblio` et est exposee sur `localhost:5433`.

## Configurer JDBC

L'application lit `db.properties` depuis le classpath. Copier `src/main/resources/db.properties.example` vers `src/main/resources/db.properties`, puis renseigner les memes identifiants que dans `.env` :

```properties
db.url=jdbc:postgresql://localhost:5433/biblio
db.username=votre_utilisateur
db.password=votre_mot_de_passe
```

`db.properties` est ignore par Git. Compose lit `.env`, mais l'application Java ne lit pas directement les variables d'environnement; les identifiants doivent donc aussi etre renseignes dans `db.properties`. La variable `DB_URL` de `.env.example` n'est pas utilisee par `DatabaseConnection`.

## Creer le schema et charger les donnees

Connecter DBeaver a PostgreSQL (`localhost`, port `5433`, base `biblio`) avec les identifiants de `.env`, puis executer dans l'ordre :

1. `sql/schema-postgres.sql`
2. `sql/data.sql`

Le script de donnees fournit des emprunts rendus, en cours et en retard pour les listes et les statistiques. Les identifiants fixes du script sont suivis d'une synchronisation des sequences PostgreSQL.

## Compiler et lancer

Compiler le projet :

```powershell
mvn clean package
```

Lancer `sn.isi.biblio.app.BiblioMain` depuis IntelliJ IDEA apres avoir configure `db.properties`. Les modules Emprunts et Statistiques sont implementes dans `LoanMenu` et `StatsMenu`; leur branchement dans `BiblioMain` reste a effectuer.

## Regles des emprunts

- Un emprunt est prevu pour 14 jours.
- Un etudiant ne peut pas avoir plus de trois emprunts en cours et ne peut pas emprunter s'il a un emprunt en retard.
- L'enregistrement de l'emprunt et la mise a jour du stock sont effectues dans la meme transaction JDBC. Un echec annule les deux changements.
- Le retour met a jour l'emprunt et le stock dans une seule transaction.
- Une penalite de 100 FCFA par jour de retard est calculee au retour.
- Le menu permet de consulter les emprunts en cours, les retards et leur nombre de jours de retard.

## Statistiques disponibles

Le menu Statistiques fournit les cinq livres les plus empruntes, les emprunts par categorie (y compris les categories a zero), les cinq etudiants les plus actifs et le taux d'occupation du fonds. Les calculs et tris sont faits dans les requetes SQL.
