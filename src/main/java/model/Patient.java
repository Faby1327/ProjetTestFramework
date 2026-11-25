package model;

import java.time.LocalDate;

public class Patient {

    private long id;
    private String numeroDossier;
    private String prenom;
    private String nom;
    private LocalDate dateNaissance;

    public Patient(
            long id,
            String numeroDossier,
            String prenom,
            String nom,
            LocalDate dateNaissance) {
        this.id = id;
        this.numeroDossier = numeroDossier;
        this.prenom = prenom;
        this.nom = nom;
        this.dateNaissance = dateNaissance;
    }

    public long getId() {
        return id;
    }

    public String getNumeroDossier() {
        return numeroDossier;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getNom() {
        return nom;
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }
}
