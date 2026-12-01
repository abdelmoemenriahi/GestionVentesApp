<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<c:set var="titrePage" value="Client"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<h1>${client.idClient == 0 ? 'Nouveau client' : 'Modifier le client'}</h1>

<c:forEach var="e" items="${erreurs}">
    <p class="erreur"><c:out value="${e}"/></p>
</c:forEach>

<form method="post" action="${pageContext.request.contextPath}/clients">
    <input type="hidden" name="action" value="save">
    <input type="hidden" name="id" value="${client.idClient}">

    <label>Raison sociale / Nom *</label><br>
    <input type="text" name="raisonSociale" size="40" value="<c:out value='${client.raisonSociale}'/>"><br>

    <label>Adresse</label><br>
    <input type="text" name="adresse" size="40" value="<c:out value='${client.adresse}'/>"><br>

    <label>Téléphone</label><br>
    <input type="text" name="telephone" value="<c:out value='${client.telephone}'/>"><br>

    <label>Email</label><br>
    <input type="text" name="email" size="40" value="<c:out value='${client.email}'/>"><br>

    <label>Identifiant fiscal</label><br>
    <input type="text" name="identifiantFiscal" value="<c:out value='${client.identifiantFiscal}'/>"><br><br>

    <button type="submit">Enregistrer</button>
    <a href="${pageContext.request.contextPath}/clients">Annuler</a>
</form>

<%@ include file="/WEB-INF/includes/footer.jsp" %>
