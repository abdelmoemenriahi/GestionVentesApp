<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<c:set var="titrePage" value="Utilisateur"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<h1>${utilisateur.idUtilisateur == 0 ? 'Nouvel utilisateur' : 'Modifier l\'utilisateur'}</h1>

<c:forEach var="e" items="${erreurs}">
    <p class="erreur"><c:out value="${e}"/></p>
</c:forEach>

<form method="post" action="${pageContext.request.contextPath}/admin/utilisateurs">
    <input type="hidden" name="action" value="save">
    <input type="hidden" name="id" value="${utilisateur.idUtilisateur}">

    <label>Nom *</label><br>
    <input type="text" name="nom" size="40" maxlength="100"
           value="<c:out value='${utilisateur.nom}'/>"><br>

    <label>Prénom *</label><br>
    <input type="text" name="prenom" size="40" maxlength="100"
           value="<c:out value='${utilisateur.prenom}'/>"><br>

    <label>Email *</label><br>
    <input type="text" name="email" size="40" maxlength="150"
           value="<c:out value='${utilisateur.email}'/>"><br>

    <label>Rôle *</label><br>
    <select name="role">
        <option value="">-- Choisir un rôle --</option>
        <c:forEach var="r" items="${roles}">
            <option value="${r}" ${utilisateur.role == r ? 'selected' : ''}>${r}</option>
        </c:forEach>
    </select><br>

    <c:if test="${utilisateur.idUtilisateur == 0}">
        <label>Mot de passe * (6 caractères minimum)</label><br>
        <input type="password" name="motDePasse" size="40"><br>
    </c:if>
    <br>

    <button type="submit">Enregistrer</button>
    <a href="${pageContext.request.contextPath}/admin/utilisateurs">Annuler</a>
</form>

<c:if test="${utilisateur.idUtilisateur != 0}">
    <h3>Réinitialiser le mot de passe</h3>
    <form method="post" action="${pageContext.request.contextPath}/admin/utilisateurs">
        <input type="hidden" name="action" value="password">
        <input type="hidden" name="id" value="${utilisateur.idUtilisateur}">

        <label>Nouveau mot de passe (6 caractères minimum)</label><br>
        <input type="password" name="motDePasse" size="40"><br><br>

        <button type="submit">Changer le mot de passe</button>
    </form>
</c:if>

<%@ include file="/WEB-INF/includes/footer.jsp" %>
