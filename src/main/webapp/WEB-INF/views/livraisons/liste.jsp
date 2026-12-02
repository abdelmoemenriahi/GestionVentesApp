<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<c:set var="titrePage" value="Livraisons"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<h1>Commandes à préparer</h1>
<table>
    <tr><th>Numéro</th><th>Date</th><th>Client</th><th>Statut</th><th></th></tr>
    <c:forEach var="cmd" items="${aPreparer}">
        <tr>
            <td><c:out value="${cmd.numero}"/></td>
            <td>${cmd.dateCommande}</td>
            <td><c:out value="${cmd.clientNom}"/></td>
            <td><span class="badge">${cmd.statut}</span></td>
            <td><a class="btn" href="${pageContext.request.contextPath}/livraisons?action=new&idCommande=${cmd.idCommande}">Établir un BL</a></td>
        </tr>
    </c:forEach>
    <c:if test="${empty aPreparer}"><tr><td colspan="5">Aucune commande à préparer.</td></tr></c:if>
</table>

<h1>Bons de livraison</h1>
<table>
    <tr><th>Numéro BL</th><th>Date</th><th>Commande</th><th>Client</th><th>Statut</th><th></th></tr>
    <c:forEach var="b" items="${livraisons}">
        <tr>
            <td><c:out value="${b.numero}"/></td>
            <td>${b.dateBl}</td>
            <td><c:out value="${b.numeroCommande}"/></td>
            <td><c:out value="${b.clientNom}"/></td>
            <td><span class="badge">${b.statut}</span></td>
            <td><a href="${pageContext.request.contextPath}/livraisons?action=detail&id=${b.idBl}">Détail</a></td>
        </tr>
    </c:forEach>
    <c:if test="${empty livraisons}"><tr><td colspan="6">Aucun bon de livraison.</td></tr></c:if>
</table>

<%@ include file="/WEB-INF/includes/footer.jsp" %>
