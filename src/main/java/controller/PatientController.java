package controller;

import framework.Controller;
import framework.Json;
import framework.ModelAndView;
import framework.Url;
import model.Patient;
import repository.PatientRepository;
import service.PatientService;
import com.google.gson.Gson;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
public class PatientController {

    private final PatientService patientService;

    public PatientController() {
        this.patientService = new PatientService(new PatientRepository());
    }

    @Url(value = "/patients", method = "GET")
    public ModelAndView listPatients() throws SQLException {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setView("patients");
        modelAndView.addObject(
                "patients",
                patientService.getAllPatients()
        );
        return modelAndView;
    }

    @Json
    @Url(value = "/api/patients", method = "GET")
    public String getAllPatientsJson() throws SQLException {
        List<Map<String, Object>> patientsJson = new ArrayList<>();

        for (Patient patient : patientService.getAllPatients()) {
            Map<String, Object> patientJson = new LinkedHashMap<>();
            patientJson.put("id", patient.getId());
            patientJson.put("numeroDossier", patient.getNumeroDossier());
            patientJson.put("prenom", patient.getPrenom());
            patientJson.put("nom", patient.getNom());
            patientJson.put("dateNaissance", patient.getDateNaissance().toString());
            patientsJson.add(patientJson);
        }

        return new Gson().toJson(patientsJson);
    }

    @Url(value = "/patient", method = "GET")
    public ModelAndView getPatient(String id) throws SQLException {
        Optional<Patient> patient = Optional.empty();
        String error = null;

        if (id == null) {
            error = "Identifiant patient manquant.";
        } else {
            try {
                long patientId = Long.parseLong(id);
                if (patientId <= 0) {
                    error = "Identifiant patient invalide.";
                } else {
                    patient = patientService.getPatientById(patientId);
                    if (patient.isEmpty()) {
                        error = "Patient introuvable.";
                    }
                }
            } catch (NumberFormatException e) {
                error = "Identifiant patient invalide.";
            }
        }

        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setView("patient");
        modelAndView.addObject("patient", patient.orElse(null));
        modelAndView.addObject("error", error);
        return modelAndView;
    }

    @Url(value = "/patient/edit", method = "GET")
    public ModelAndView editPatientForm(String id) throws SQLException {
        long patientId;
        try {
            patientId = Long.parseLong(id);
        } catch (NumberFormatException | NullPointerException e) {
            return patientError("Identifiant patient invalide.");
        }

        Optional<Patient> patient = patientService.getPatientById(patientId);
        if (patient.isEmpty()) {
            return patientError("Patient introuvable.");
        }

        return patientEditForm(patient.get(), null);
    }

    @Url(value = "/patient/update", method = "POST")
    public ModelAndView updatePatient(
            String id,
            String numeroDossier,
            String prenom,
            String nom,
            String dateNaissance) throws SQLException {
        long patientId;
        try {
            patientId = Long.parseLong(id);
        } catch (NumberFormatException | NullPointerException e) {
            return patientError("Identifiant patient invalide.");
        }

        Optional<Patient> existingPatient =
                patientService.getPatientById(patientId);
        if (existingPatient.isEmpty()) {
            return patientError("Patient introuvable.");
        }

        try {
            boolean updated = patientService.updatePatient(
                    patientId,
                    numeroDossier,
                    prenom,
                    nom,
                    dateNaissance
            );
            if (!updated) {
                return patientError("Patient introuvable.");
            }
        } catch (IllegalArgumentException e) {
            Patient submittedPatient = new Patient(
                    patientId,
                    numeroDossier,
                    prenom,
                    nom,
                    parseDateOrExisting(dateNaissance, existingPatient.get())
            );
            return patientEditForm(submittedPatient, e.getMessage());
        }

        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setView("patient");
        modelAndView.addObject(
                "patient",
                patientService.getPatientById(patientId).orElse(null)
        );
        modelAndView.addObject("success", "Patient modifié avec succès.");
        return modelAndView;
    }

    @Url(value = "/patient/delete", method = "POST")
    public ModelAndView deletePatient(String id) throws SQLException {
        long patientId;
        try {
            patientId = Long.parseLong(id);
        } catch (NumberFormatException | NullPointerException e) {
            return patientError("Identifiant patient invalide.");
        }

        if (patientId <= 0) {
            return patientError("Identifiant patient invalide.");
        }

        if (!patientService.deletePatient(patientId)) {
            return patientError("Patient introuvable.");
        }

        ModelAndView modelAndView = listPatients();
        modelAndView.addObject("success", "Patient supprimé avec succès.");
        return modelAndView;
    }

    @Url(value = "/patient/new", method = "GET")
    public ModelAndView newPatientForm() {
        return patientForm(null, null, null, null, null);
    }

    @Url(value = "/patient/create", method = "POST")
    public ModelAndView createPatient(
            String numeroDossier,
            String prenom,
            String nom,
            String dateNaissance) throws SQLException {
        try {
            patientService.createPatient(
                    numeroDossier,
                    prenom,
                    nom,
                    dateNaissance
            );
        } catch (IllegalArgumentException e) {
            return patientForm(
                    numeroDossier,
                    prenom,
                    nom,
                    dateNaissance,
                    e.getMessage()
            );
        }

        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setView("patients");
        modelAndView.addObject("patients", patientService.getAllPatients());
        modelAndView.addObject("success", "Patient ajouté avec succès.");
        return modelAndView;
    }

    private ModelAndView patientForm(
            String numeroDossier,
            String prenom,
            String nom,
            String dateNaissance,
            String error) {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setView("patient-form");
        modelAndView.addObject("numeroDossier", numeroDossier);
        modelAndView.addObject("prenom", prenom);
        modelAndView.addObject("nom", nom);
        modelAndView.addObject("dateNaissance", dateNaissance);
        modelAndView.addObject("error", error);
        return modelAndView;
    }

    private ModelAndView patientError(String error) {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setView("patient");
        modelAndView.addObject("patient", null);
        modelAndView.addObject("error", error);
        return modelAndView;
    }

    private ModelAndView patientEditForm(Patient patient, String error) {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setView("patient-edit");
        modelAndView.addObject("patient", patient);
        modelAndView.addObject("error", error);
        return modelAndView;
    }

    private java.time.LocalDate parseDateOrExisting(
            String dateNaissance,
            Patient existingPatient) {
        try {
            return java.time.LocalDate.parse(dateNaissance);
        } catch (RuntimeException e) {
            return existingPatient.getDateNaissance();
        }
    }
}
