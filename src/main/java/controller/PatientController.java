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
}
