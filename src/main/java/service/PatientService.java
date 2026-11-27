package service;

import model.Patient;
import repository.PatientRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public List<Patient> getAllPatients() throws SQLException {
        return patientRepository.findAll();
    }

    public Optional<Patient> getPatientById(long id) throws SQLException {
        return patientRepository.getById(id);
    }

    public Patient createPatient(
            String numeroDossier,
            String prenom,
            String nom,
            String dateNaissance) throws SQLException {
        String cleanedNumeroDossier =
                requiredValue(numeroDossier, "Le numéro de dossier", 30);
        String cleanedPrenom = requiredValue(prenom, "Le prénom", 100);
        String cleanedNom = requiredValue(nom, "Le nom", 100);
        String cleanedDate = requiredValue(dateNaissance, "La date de naissance", 10);

        LocalDate parsedDate;
        try {
            parsedDate = LocalDate.parse(cleanedDate);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "La date de naissance doit être au format AAAA-MM-JJ."
            );
        }

        try {
            return patientRepository.create(
                    cleanedNumeroDossier,
                    cleanedPrenom,
                    cleanedNom,
                    parsedDate
            );
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException(
                        "Ce numéro de dossier existe déjà."
                );
            }
            throw e;
        }
    }

    public boolean deletePatient(long id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Identifiant patient invalide.");
        }

        return patientRepository.deleteById(id);
    }

    public boolean updatePatient(
            long id,
            String numeroDossier,
            String prenom,
            String nom,
            String dateNaissance) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Identifiant patient invalide.");
        }

        String cleanedNumeroDossier =
                requiredValue(numeroDossier, "Le numéro de dossier", 30);
        String cleanedPrenom = requiredValue(prenom, "Le prénom", 100);
        String cleanedNom = requiredValue(nom, "Le nom", 100);
        String cleanedDate = requiredValue(dateNaissance, "La date de naissance", 10);

        LocalDate parsedDate;
        try {
            parsedDate = LocalDate.parse(cleanedDate);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "La date de naissance doit être au format AAAA-MM-JJ."
            );
        }

        try {
            return patientRepository.update(
                    id,
                    cleanedNumeroDossier,
                    cleanedPrenom,
                    cleanedNom,
                    parsedDate
            );
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException(
                        "Ce numéro de dossier existe déjà."
                );
            }
            throw e;
        }
    }

    private String requiredValue(String value, String label, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " est obligatoire.");
        }

        String cleanedValue = value.trim();
        if (cleanedValue.length() > maxLength) {
            throw new IllegalArgumentException(
                    label + " ne doit pas dépasser " + maxLength + " caractères."
            );
        }

        return cleanedValue;
    }
}
