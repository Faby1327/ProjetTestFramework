<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%
    String id = (String) request.getAttribute("id");
    String numeroDossier = (String) request.getAttribute("numeroDossier");
    String prenom = (String) request.getAttribute("prenom");
    String nom = (String) request.getAttribute("nom");
    String dateNaissance = (String) request.getAttribute("dateNaissance");
    String error = (String) request.getAttribute("error");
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
    <title>Modifier un patient</title>
    <style>
        body { font-family: sans-serif; margin: 2rem auto; max-width: 600px; padding: 0 1rem; }
        label { display: block; margin-top: 1rem; }
        input { box-sizing: border-box; margin-top: 0.3rem; padding: 0.5rem; width: 100%; }
        button { margin-top: 1rem; padding: 0.55rem 1rem; }
        .error { color: #a00; }
    </style>
</head>
<body>
    <h1>Modifier un patient</h1>

    <% if (error != null && !error.isBlank()) { %>
        <p class="error"><%= escapeHtml(error) %></p>
    <% } %>

    <form action="<%= request.getContextPath() %>/patient/update" method="post">
        <input type="hidden" name="id" value="<%= escapeHtml(id) %>">

        <label for="numeroDossier">Numéro de dossier</label>
        <input id="numeroDossier" name="numeroDossier" type="text"
               maxlength="30" required
               value="<%= escapeHtml(numeroDossier) %>">

        <label for="prenom">Prénom</label>
        <input id="prenom" name="prenom" type="text"
               maxlength="100" required
               value="<%= escapeHtml(prenom) %>">

        <label for="nom">Nom</label>
        <input id="nom" name="nom" type="text"
               maxlength="100" required
               value="<%= escapeHtml(nom) %>">

        <label for="dateNaissance">Date de naissance</label>
        <input id="dateNaissance" name="dateNaissance" type="date" required
               value="<%= escapeHtml(dateNaissance) %>">

        <button type="submit">Enregistrer les modifications</button>
    </form>

    <p><a href="<%= request.getContextPath() %>/patient?id=<%= escapeHtml(id) %>">Annuler et revenir au détail</a></p>
</body>
</html>
