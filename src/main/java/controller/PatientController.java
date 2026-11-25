package controller;

import framework.Controller;
import framework.ModelAndView;
import framework.Url;
import repository.PatientRepository;
import service.PatientService;

import java.sql.SQLException;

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
}
