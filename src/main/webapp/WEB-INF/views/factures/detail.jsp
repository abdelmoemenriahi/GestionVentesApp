
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<c:set var="titrePage" value="Facture ${facture.numero}"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<h1>Facture <c:out value="${facture.numero}"/></h1>
<c:if test="${not empty erreur}">
    <p class="erreur"><c:out value="${erreur}"/></p>
</c:if>

<p>
    Client : <strong><c:out value="${facture.clientNom}"/></strong>
    <br>
    Date : ${facture.dateFacture}
    <br>
    Statut : <span class="badge">${facture.statut}</span>
</p>

<h3>Détail des lignes</h3>

<table>
    <tr>
        <th>Bon de livraison</th>
        <th>Référence</th>
        <th>Désignation</th>
        <th>Quantité</th>
        <th>Prix unitaire HT</th>
        <th>TVA %</th>
        <th>Montant HT</th>
        <th>Montant TVA</th>
        <th>Montant TTC</th>
    </tr>

    <c:forEach var="l" items="${facture.lignes}">
        <tr>
            <td><c:out value="${l.numeroBl}"/></td>
            <td><c:out value="${l.reference}"/></td>
            <td><c:out value="${l.designation}"/></td>
            <td>${l.quantiteFacturee}</td>
            <td>${l.prixUnitaireHt}</td>
            <td>${l.tauxTva}</td>
            <td>${l.montantHt}</td>
            <td>${l.montantTva}</td>
            <td>${l.montantTtc}</td>
        </tr>
    </c:forEach>

    <c:if test="${empty facture.lignes}">
        <tr>
            <td colspan="9">Aucune ligne dans cette facture.</td>
        </tr>
    </c:if>
</table>

<br>

<table>
    <tr>
        <th>Total HT</th>
        <td>${facture.montantHt}</td>
    </tr>
    <tr>
        <th>Total TVA</th>
        <td>${facture.montantTva}</td>
    </tr>
    <tr>
        <th>Total TTC</th>
        <td><strong>${facture.montantTtc}</strong></td>
    </tr>
</table>
<c:if test="${facture.statut eq 'NON_REGLEE'}">
    <form method="post"
          action="${pageContext.request.contextPath}/factures"
          onsubmit="return confirm('Annuler cette facture ?');">
        <input type="hidden" name="action" value="annuler">
        <input type="hidden" name="id" value="${facture.idFacture}">
        <button type="submit">Annuler la facture</button>
    </form>
</c:if>

<c:if test="${facture.statut eq 'PARTIELLEMENT_REGLEE'}">
    <p>Une facture avec des règlements ne peut pas être annulée.</p>
</c:if>
<p>
    <a href="${pageContext.request.contextPath}/factures">
        &larr; Retour aux factures
    </a>
</p>

<%@ include file="/WEB-INF/includes/footer.jsp" %>

