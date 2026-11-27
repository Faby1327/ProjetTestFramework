<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="model.Patient" %>
<%
    Patient patient = (Patient) request.getAttribute("patient");
    String error = (String) request.getAttribute("error");
    String success = (String) request.getAttribute("success");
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
    <title>Détail du patient</title>
    <style>
        body { font-family: sans-serif; margin: 2rem auto; max-width: 700px; padding: 0 1rem; }
        dt { font-weight: bold; margin-top: 1rem; }
        dd { margin: 0.25rem 0 0; }
        .delete-button { background: #a00; border: 0; color: white; cursor: pointer; margin-top: 1rem; padding: 0.6rem 1rem; }
        .edit-button { background: #2457a7; border: 0; color: white; cursor: pointer; display: inline-block; margin-top: 1rem; padding: 0.6rem 1rem; text-decoration: none; }
        .actions { align-items: center; display: flex; gap: 0.75rem; }
        .actions form { margin: 0; }
    </style>
</head>
<body>
    <h1>Détail du patient</h1>

    <% if (success != null && !success.isBlank()) { %>
        <p><%= escapeHtml(success) %></p>
    <% } %>

    <% if (error != null && !error.isBlank()) { %>
        <p><%= escapeHtml(error) %></p>
    <% } else if (patient != null) { %>
        <dl>
            <dt>Identifiant</dt>
            <dd><%= patient.getId() %></dd>

            <dt>Numéro de dossier</dt>
            <dd><%= escapeHtml(patient.getNumeroDossier()) %></dd>

            <dt>Prénom</dt>
            <dd><%= escapeHtml(patient.getPrenom()) %></dd>

            <dt>Nom</dt>
            <dd><%= escapeHtml(patient.getNom()) %></dd>

            <dt>Date de naissance</dt>
            <dd><%= escapeHtml(patient.getDateNaissance().toString()) %></dd>
        </dl>

        <div class="actions">
            <a class="edit-button"
               href="<%= request.getContextPath() %>/patient/edit?id=<%= patient.getId() %>">
                Modifier
            </a>
            <form action="<%= request.getContextPath() %>/patient/delete"
                  method="post"
                  onsubmit="return confirm('Supprimer définitivement ce patient ?');">
                <input type="hidden" name="id" value="<%= patient.getId() %>">
                <button class="delete-button" type="submit">Supprimer ce patient</button>
            </form>
        </div>
    <% } else { %>
        <p>Les informations du patient ne sont pas disponibles.</p>
    <% } %>

    <p><a href="<%= request.getContextPath() %>/patients">Retour à la liste</a></p>
</body>
</html>
