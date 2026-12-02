
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html" pageEncoding="UTF-8" %>

<c:set var="titrePage" value="Gestion des règlements"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<h1>Gestion des règlements</h1>

<p>Consultez les factures et leurs montants restants à payer.</p>

<table>
    <tr>
        <th>Numéro facture</th>
        <th>Date</th>
        <th>Client</th>
        <th>Montant TTC</th>
        <th>Déjà réglé</th>
        <th>Reste à payer</th>
        <th>Statut</th>
        <th>Action</th>
    </tr>

    <c:forEach var="f" items="${factures}">
        <tr>
            <td><c:out value="${f.numero}"/></td>
            <td>${f.dateFacture}</td>
            <td><c:out value="${f.clientNom}"/></td>
            <td>${f.montantTtc}</td>
            <td>${montantsRegles[f.idFacture]}</td>
            <td>
                <strong>${restesAPayer[f.idFacture]}</strong>
            </td>
            <td>
                <span class="badge">
                    <c:out value="${f.statut}"/>
                </span>
            </td>
            <td>
                <a href="${pageContext.request.contextPath}/reglements?action=detail&id=${f.idFacture}">
                    Gérer les règlements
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

