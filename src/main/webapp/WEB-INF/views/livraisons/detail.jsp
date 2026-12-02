<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<c:set var="titrePage" value="BL ${bl.numero}"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<h1>Bon de livraison <c:out value="${bl.numero}"/></h1>
<p>
    Date : ${bl.dateBl} |
    Client : <strong><c:out value="${bl.clientNom}"/></strong> |
    Commande : <a href="${pageContext.request.contextPath}/commandes?action=detail&id=${bl.idCommande}"><c:out value="${bl.numeroCommande}"/></a> |
    Statut : <span class="badge">${bl.statut}</span>
</p>

<table>
    <tr><th>Référence</th><th>Désignation</th><th>Quantité livrée</th></tr>
    <c:forEach var="l" items="${bl.lignes}">
        <tr>
            <td><c:out value="${l.reference}"/></td>
            <td><c:out value="${l.designation}"/></td>
            <td>${l.quantiteLivree}</td>
        </tr>
    </c:forEach>
</table>

<p><a href="${pageContext.request.contextPath}/livraisons">&larr; Retour aux livraisons</a></p>

<%@ include file="/WEB-INF/includes/footer.jsp" %>