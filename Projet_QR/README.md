# Projet QR des patients

Cette application Java autonome récupère la liste des patients depuis
l'API HTTP du projet `Projet_test_framework` et génère un QR code par patient.

## Prérequis

- Java 17
- Maven
- `Projet_test_framework` démarré sur Tomcat

## Lancement

Depuis ce répertoire :

```bash
mvn compile exec:java
```

Les images sont générées dans `qrcodes/patients/<id>/qrcode.png`.

Par défaut, l'application appelle
`http://localhost:8080/test_framework/api/patients` et encode dans chaque QR
`http://localhost:8080/test_framework/patient?id=<id>`.

Pour remplacer ces adresses (par exemple pour scanner depuis un téléphone),
définir `PATIENTS_API_URL` et `PATIENT_DETAIL_URL_BASE` avant le lancement.
L'URL de détail doit se terminer par `/patient`, sans paramètre `id`.
