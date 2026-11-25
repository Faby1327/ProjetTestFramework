package controller;

import framework.Controller;
import framework.Autorisation;
import framework.Url;
import framework.Authentification;
import framework.Json;
import framework.ModelAndView;
import framework.Session;
import model.Personne;
import framework.MapFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;


@Controller
public class UserController {

    @Url(value="/login", method="GET")
        public ModelAndView loginGet(){

            ModelAndView mv =
                    new ModelAndView();


            mv.setView("login");


            mv.addObject(
                    "nom",
                    "Jean"
            );


            mv.addObject(
                    "age",
                    21
            );


            return mv;
        }

    @Url(value="/login", method="POST")
    public String loginPost() {
        return "UserController.loginPost()";
    }

    @Json
    @Url(value="/personne", method="GET")
    public String personne() {
        return "{\"id\":1,\"nom\":\"Jean\"}";
    }

    @Json
    @Url(value="/personne-objet", method="GET")
    public Personne personneObjet() {

        return new Personne("Piere", "Jean", 20);
    }

    @Url(value = "/personne", method = "POST")
    public String personne(String nom, String prenom, int age) {

        return "Nom : " + nom
                + "\nPrénom : " + prenom
                + "\nAge : " + age;
    }


        @Url(value = "/personne-objet", method = "POST")
        public String personneObjet(Personne personne) {

            return "Nom : " + personne.getNom()
                    + "\nPrénom : " + personne.getPrenom()
                    + "\nAge : " + personne.getAge();
        }

          @Url(value = "/personne-photo", method = "POST")
    public String enregistrerPhoto(
            String nom,
            String prenom,
            int age,
            MapFile photo) throws IOException {

        if (photo == null || photo.getContenu() == null
                || photo.getContenu().length == 0) {

            return "Erreur : aucune photo n'a été envoyée.";
        }

        // Dossier choisi par le développeur
        Path dossier = Path.of(
                "/home/asus/Documents/s5/sprint/Projet_test_framework/photos"
        );

        // Créer le dossier s'il n'existe pas
        Files.createDirectories(dossier);

        // Générer un nom de fichier unique
        String nomFichier =
                java.util.UUID.randomUUID().toString()
                + photo.getExtension().toLowerCase();

        // Construire le chemin complet
        Path destination = dossier.resolve(nomFichier);

        // Enregistrer le contenu de l'image
        Files.write(destination, photo.getContenu());

        // Retourner un message de réussite
        return "Photo enregistrée avec succès !\n"
                + "Nom : " + nom + "\n"
                + "Prénom : " + prenom + "\n"
                + "Âge : " + age + "\n"
                + "Fichier : " + nomFichier + "\n"
                + "Emplacement : " + destination;
    }



     @Url(value = "/connexion", method = "GET")
    public String connexion(Session session) {

        session.set("utilisateur", "MANAGER");
        session.set("role", "MANAGER");

        return "Connexion réussie !";
    }

    // Accessible uniquement si connecté
    @Authentification
    @Url(value = "/profil", method = "GET")
    public String profil(Session session) {

        String utilisateur =
                (String) session.get("utilisateur");

        String role =
                (String) session.get("role");

        return "Bienvenue " + utilisateur
                + " ! Votre rôle est : " + role;
    }

    // Accessible uniquement si connecté
    @Authentification
    @Url(value = "/deconnexion", method = "GET")
    public String deconnexion(Session session) {

        session.vider();

        return "Déconnexion réussie !";
    }

    // Accessible sans connexion
    @Url(value = "/accueil", method = "GET")
    public String accueil() {

        return "Bienvenue sur notre application !";
    }

    @Autorisation(role = "RH")
    @Url(value = "/demandes-rh", method = "GET")
    public String demandesRH() {
        return "Bienvenue dans la gestion RH.";
    }

    @Autorisation(role = "MANAGER")
    @Url(value = "/mes-demandes", method = "GET")
    public String mesDemandes() {
        return "Bienvenue dans vos demandes.";
    }

}