<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<c:set var="titrePage" value="Nouvelle commande"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<h1>Nouvelle commande</h1>
<c:if test="${not empty erreur}"><p class="erreur"><c:out value="${erreur}"/></p></c:if>

<form method="post" action="${pageContext.request.contextPath}/commandes">
    <input type="hidden" name="action" value="creer">

    <label>Client *</label><br>
    <select name="idClient">
        <option value="0">-- Choisir --</option>
        <c:forEach var="cl" items="${clients}">
            <option value="${cl.idClient}" ${cl.idClient == clientSaisi ? 'selected' : ''}>
                <c:out value="${cl.raisonSociale}"/>
            </option>
        </c:forEach>
    </select><br>

    <label>Date *</label><br>
    <input type="date" name="date" value="${dateSaisie}"><br><br>

    <button type="submit">Créer le brouillon</button>
    <a href="${pageContext.request.contextPath}/commandes">Annuler</a>
</form>

<%@ include file="/WEB-INF/includes/footer.jsp" %>
