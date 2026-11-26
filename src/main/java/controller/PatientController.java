package controller;

import framework.Controller;
import framework.ModelAndView;
import framework.Url;
import model.Patient;
import repository.PatientRepository;
import service.PatientService;

import java.sql.SQLException;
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
}
