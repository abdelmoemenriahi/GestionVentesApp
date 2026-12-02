

<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<c:set var="titrePage" value="Factures"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<h1>Factures</h1>

<p>
    <a class="btn" href="${pageContext.request.contextPath}/factures?action=new">
        + Nouvelle facture
    </a>
</p>

<table>
    <tr>
        <th>Numéro</th>
        <th>Date</th>
        <th>Client</th>
        <th>Montant HT</th>
        <th>TVA</th>
        <th>Montant TTC</th>
        <th>Statut</th>
        <th></th>
    </tr>

    <c:forEach var="f" items="${factures}">
        <tr>
            <td><c:out value="${f.numero}"/></td>
            <td>${f.dateFacture}</td>
            <td><c:out value="${f.clientNom}"/></td>
            <td>${f.montantHt}</td>
            <td>${f.montantTva}</td>
            <td><strong>${f.montantTtc}</strong></td>
            <td><span class="badge">${f.statut}</span></td>
            <td>
                <a href="${pageContext.request.contextPath}/factures?action=detail&id=${f.idFacture}">
                    Détail
                </a>
            </td>
        </tr>
    </c:forEach>

    <c:if test="${empty factures}">
        <tr>
            <td colspan="8">Aucune facture enregistrée.</td>
        </tr>
    </c:if>
</table>

<%@ include file="/WEB-INF/includes/footer.jsp" %>
