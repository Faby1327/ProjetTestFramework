package repository;

import database.Database;
import model.Patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PatientRepository {

    private static final String FIND_ALL_SQL =
            "SELECT id, numero_dossier, prenom, nom, date_naissance "
                    + "FROM patients ORDER BY id";

    public List<Patient> findAll() throws SQLException {
        List<Patient> patients = new ArrayList<>();

        try (Connection connection = Database.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_ALL_SQL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                patients.add(new Patient(
                        resultSet.getLong("id"),
                        resultSet.getString("numero_dossier"),
                        resultSet.getString("prenom"),
                        resultSet.getString("nom"),
                        resultSet.getDate("date_naissance").toLocalDate()
                ));
            }
        }

        return patients;
    }
}
