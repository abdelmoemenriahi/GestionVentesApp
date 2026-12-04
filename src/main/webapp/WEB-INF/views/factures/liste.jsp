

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
<form method="get" action="${pageContext.request.contextPath}/factures">

    <input type="text" name="numero" placeholder="Numéro de facture"
           value="<c:out value='${numeroSaisi}'/>">

    <select name="client">
        <option value="0">-- Tous les clients --</option>
        <c:forEach var="cl" items="${clients}">
            <option value="${cl.idClient}"
                    ${clientFiltre == cl.idClient ? 'selected' : ''}>
                <c:out value="${cl.raisonSociale}"/>
            </option>
        </c:forEach>
    </select>

    <select name="statut">
        <option value="">-- Tous les statuts --</option>
        <option value="NON_REGLEE" ${statutFiltre == 'NON_REGLEE' ? 'selected' : ''}>Non réglée</option>
        <option value="PARTIELLEMENT_REGLEE" ${statutFiltre == 'PARTIELLEMENT_REGLEE' ? 'selected' : ''}>Partiellement réglée</option>
        <option value="REGLEE" ${statutFiltre == 'REGLEE' ? 'selected' : ''}>Réglée</option>
        <option value="ANNULEE" ${statutFiltre == 'ANNULEE' ? 'selected' : ''}>Annulée</option>
    </select>

    <button type="submit">Rechercher</button>
    <a href="${pageContext.request.contextPath}/factures">Réinitialiser</a>
</form>
<br>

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
