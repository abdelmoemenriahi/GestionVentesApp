<%-- 
    Document   : dashboard.jsp
    Created on : Dec 1, 2026, 9:49:25 PM
    Author     : Moemen
--%>

<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Tableau de bord</title>
</head>
<body>
    <h1>Tableau de bord</h1>
   <p>Bienvenue ${sessionScope.user.prenom} ${sessionScope.user.nom} (${sessionScope.user.role})</p>
    <a href="${pageContext.request.contextPath}/logout">Déconnexion</a>
</body>
</html>