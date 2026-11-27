package repository;

import database.Database;
import model.Patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

public class PatientRepository {

    private static final String PATIENT_COLUMNS =
            "id, numero_dossier, prenom, nom, date_naissance";

    private static final String FIND_ALL_SQL =
            "SELECT " + PATIENT_COLUMNS + " "
                    + "FROM patients ORDER BY id";

    private static final String FIND_BY_ID_SQL =
            "SELECT " + PATIENT_COLUMNS + " FROM patients WHERE id = ?";

    private static final String INSERT_SQL =
            "INSERT INTO patients "
                    + "(numero_dossier, prenom, nom, date_naissance) "
                    + "VALUES (?, ?, ?, ?) RETURNING id";

    private static final String DELETE_BY_ID_SQL =
            "DELETE FROM patients WHERE id = ?";

    private static final String UPDATE_BY_ID_SQL =
            "UPDATE patients SET numero_dossier = ?, prenom = ?, nom = ?, "
                    + "date_naissance = ? WHERE id = ?";

    public List<Patient> findAll() throws SQLException {
        List<Patient> patients = new ArrayList<>();

        try (Connection connection = Database.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_ALL_SQL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                patients.add(mapPatient(resultSet));
            }
        }

        return patients;
    }

    public Optional<Patient> getById(long id) throws SQLException {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_ID_SQL)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }

                return Optional.of(mapPatient(resultSet));
            }
        }
    }

    public Patient create(
            String numeroDossier,
            String prenom,
            String nom,
            LocalDate dateNaissance) throws SQLException {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(INSERT_SQL)) {

            statement.setString(1, numeroDossier);
            statement.setString(2, prenom);
            statement.setString(3, nom);
            statement.setDate(4, java.sql.Date.valueOf(dateNaissance));

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException(
                            "L'insertion du patient n'a retourné aucun identifiant."
                    );
                }

                return new Patient(
                        resultSet.getLong("id"),
                        numeroDossier,
                        prenom,
                        nom,
                        dateNaissance
                );
            }
        }
    }

    public boolean deleteById(long id) throws SQLException {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(DELETE_BY_ID_SQL)) {

            statement.setLong(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean update(
            long id,
            String numeroDossier,
            String prenom,
            String nom,
            LocalDate dateNaissance) throws SQLException {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(UPDATE_BY_ID_SQL)) {

            statement.setString(1, numeroDossier);
            statement.setString(2, prenom);
            statement.setString(3, nom);
            statement.setDate(4, java.sql.Date.valueOf(dateNaissance));
            statement.setLong(5, id);

            return statement.executeUpdate() == 1;
        }
    }

    private Patient mapPatient(ResultSet resultSet) throws SQLException {
        return new Patient(
                resultSet.getLong("id"),
                resultSet.getString("numero_dossier"),
                resultSet.getString("prenom"),
                resultSet.getString("nom"),
                resultSet.getDate("date_naissance").toLocalDate()
        );
    }
}
