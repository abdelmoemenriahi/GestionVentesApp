<%-- 
    Document   : dashboard.jsp
    Created on : Dec 1, 2026, 9:49:25 PM
    Author     : Moemen
--%>

<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<c:set var="titrePage" value="Tableau de bord"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<h1>Tableau de bord</h1>
<p>Bienvenue <c:out value="${user.prenom} ${user.nom}"/>.</p>

<%@ include file="/WEB-INF/includes/footer.jsp" %>