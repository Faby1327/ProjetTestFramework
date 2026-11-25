<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, model.Patient" %>
<%
    List<Patient> patients =
            (List<Patient>) request.getAttribute("patients");
%>
<%!
    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }

        StringBuilder escaped = new StringBuilder();
        for (char character : value.toCharArray()) {
            switch (character) {
                case '&':
                    escaped.append("&amp;");
                    break;
                case '<':
                    escaped.append("&lt;");
                    break;
                case '>':
                    escaped.append("&gt;");
                    break;
                case '"':
                    escaped.append("&quot;");
                    break;
                case '\'':
                    escaped.append("&#39;");
                    break;
                default:
                    escaped.append(character);
            }
        }
        return escaped.toString();
    }
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Patients</title>
    <style>
        body { font-family: sans-serif; margin: 2rem auto; max-width: 900px; padding: 0 1rem; }
        table { border-collapse: collapse; width: 100%; }
        th, td { border: 1px solid #ccc; padding: 0.65rem; text-align: left; }
        th { background: #f2f2f2; }
        .button { background: #2457a7; border-radius: 4px; color: white; display: inline-block; padding: 0.55rem 1rem; text-decoration: none; }
    </style>
</head>
<body>
    <h1>Liste des patients</h1>

    <% String success = (String) request.getAttribute("success"); %>
    <% if (success != null) { %>
        <p><%= escapeHtml(success) %></p>
    <% } %>

    <p>
        <a class="button" href="<%= request.getContextPath() %>/patient/new">
            Ajouter un patient
        </a>
    </p>

    <% if (patients == null || patients.isEmpty()) { %>
        <p>Aucun patient trouvé.</p>
    <% } else { %>
        <table>
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Numéro de dossier</th>
                    <th>Prénom</th>
                    <th>Nom</th>
                    <th>Date de naissance</th>
                    <th>Détail</th>
                </tr>
            </thead>
            <tbody>
                <% for (Patient patient : patients) { %>
                    <tr>
                        <td><%= patient.getId() %></td>
                        <td><%= escapeHtml(patient.getNumeroDossier()) %></td>
                        <td><%= escapeHtml(patient.getPrenom()) %></td>
                        <td><%= escapeHtml(patient.getNom()) %></td>
                        <td><%= escapeHtml(patient.getDateNaissance().toString()) %></td>
                        <td>
                            <a href="<%= request.getContextPath() %>/patient?id=<%= patient.getId() %>">
                                Voir le détail
                            </a>
                        </td>
                    </tr>
                <% } %>
            </tbody>
        </table>
    <% } %>
</body>
</html>
