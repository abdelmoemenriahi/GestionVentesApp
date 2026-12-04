
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title><c:out value="${titrePage}"/> - GestionVentes</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>
<body>
<nav>
    <strong>GestionVentes</strong>
    <a href="${pageContext.request.contextPath}/dashboard">Tableau de bord</a>

    <c:if test="${user.role == 'ADMIN' or user.role == 'COMMERCIAL'}">
        <a href="${pageContext.request.contextPath}/clients">Clients</a>
    </c:if>
    <c:if test="${user.role == 'ADMIN' or user.role == 'COMMERCIAL' or user.role == 'MAGASINIER'}">
        <a href="${pageContext.request.contextPath}/produits">Produits</a>
        <a href="${pageContext.request.contextPath}/commandes">Commandes</a>
    </c:if>
    <c:if test="${user.role == 'ADMIN' or user.role == 'MAGASINIER'}">
        <a href="${pageContext.request.contextPath}/livraisons">Livraisons</a>
    </c:if>
    <c:if test="${user.role == 'ADMIN' or user.role == 'COMPTABLE'}">
        <a href="${pageContext.request.contextPath}/factures">Factures</a>
        <a href="${pageContext.request.contextPath}/reglements">Règlements</a>
    </c:if>
    <c:if test="${user.role == 'ADMIN'}">
        <a href="${pageContext.request.contextPath}/admin/utilisateurs">Utilisateurs</a>
    </c:if>
    <span class="spacer"></span>
    <span class="user"><c:out value="${user.prenom} ${user.nom}"/> (<c:out value="${user.role}"/>)</span>
    <a href="${pageContext.request.contextPath}/logout">Déconnexion</a>
</nav>
<main>