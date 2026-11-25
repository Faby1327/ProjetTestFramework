package service;

import model.Patient;
import repository.PatientRepository;

import java.sql.SQLException;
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
}
