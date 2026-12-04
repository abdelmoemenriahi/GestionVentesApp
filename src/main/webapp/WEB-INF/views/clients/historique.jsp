
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<c:set var="titrePage" value="Historique client"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<h1>Historique : <c:out value="${client.raisonSociale}"/></h1>

<p>
    Téléphone : <c:out value="${client.telephone}"/> |
    Email : <c:out value="${client.email}"/> |
    Identifiant fiscal : <c:out value="${client.identifiantFiscal}"/>
</p>

<h3>Commandes</h3>
<table>
    <tr>
        <th>Numéro</th><th>Date</th><th>Statut</th><th></th>
    </tr>
    <c:forEach var="cmd" items="${commandes}">
        <tr>
            <td><c:out value="${cmd.numero}"/></td>
            <td>${cmd.dateCommande}</td>
            <td><span class="badge">${cmd.statut}</span></td>
            <td>
                <a href="${pageContext.request.contextPath}/commandes?action=detail&id=${cmd.idCommande}">Détail</a>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty commandes}">
        <tr><td colspan="4">Aucune commande pour ce client.</td></tr>
    </c:if>
</table>

<h3>Factures</h3>
<table>
    <tr>
        <th>Numéro</th><th>Date</th><th>Montant TTC</th><th>Statut</th><th></th>
    </tr>
    <c:forEach var="f" items="${factures}">
        <tr>
            <td><c:out value="${f.numero}"/></td>
            <td>${f.dateFacture}</td>
            <td>${f.montantTtc}</td>
            <td><span class="badge">${f.statut}</span></td>
            <td>
                <c:if test="${user.role == 'ADMIN' or user.role == 'COMPTABLE'}">
                    <a href="${pageContext.request.contextPath}/factures?action=detail&id=${f.idFacture}">Détail</a>
                </c:if>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty factures}">
        <tr><td colspan="5">Aucune facture pour ce client.</td></tr>
    </c:if>
</table>

<p><a href="${pageContext.request.contextPath}/clients">&larr; Retour aux clients</a></p>

<%@ include file="/WEB-INF/includes/footer.jsp" %>