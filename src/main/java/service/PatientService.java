package service;

import model.Patient;
import repository.PatientRepository;

import java.sql.SQLException;
import java.util.List;

public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public List<Patient> getAllPatients() throws SQLException {
        return patientRepository.findAll();
    }
}
