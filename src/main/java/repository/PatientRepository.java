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

public class PatientRepository {

    private static final String PATIENT_COLUMNS =
            "id, numero_dossier, prenom, nom, date_naissance";

    private static final String FIND_ALL_SQL =
            "SELECT " + PATIENT_COLUMNS + " "
                    + "FROM patients ORDER BY id";

    private static final String FIND_BY_ID_SQL =
            "SELECT " + PATIENT_COLUMNS + " FROM patients WHERE id = ?";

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
