
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html" pageEncoding="UTF-8" %>

<c:set var="titrePage" value="Règlements - ${facture.numero}"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<h1>Règlements de la facture <c:out value="${facture.numero}"/></h1>

<c:if test="${not empty erreur}">
    <p class="erreur"><c:out value="${erreur}"/></p>
</c:if>

<h3>Informations de la facture</h3>

<table>
    <tr>
        <th>Numéro</th>
        <td><c:out value="${facture.numero}"/></td>
    </tr>
    <tr>
        <th>Client</th>
        <td><c:out value="${facture.clientNom}"/></td>
    </tr>
    <tr>
        <th>Date</th>
        <td>${facture.dateFacture}</td>
    </tr>
    <tr>
        <th>Montant TTC</th>
        <td><strong>${facture.montantTtc}</strong></td>
    </tr>
    <tr>
        <th>Total réglé</th>
        <td>${totalRegle}</td>
    </tr>
    <tr>
        <th>Reste à payer</th>
        <td><strong>${resteAPayer}</strong></td>
    </tr>
    <tr>
        <th>Statut</th>
        <td>
            <span class="badge">
                <c:out value="${facture.statut}"/>
            </span>
        </td>
    </tr>
</table>

<c:if test="${facture.statut ne 'ANNULEE' and resteAPayer gt 0}">

    <h3>Enregistrer un règlement</h3>

    <form method="post"
          action="${pageContext.request.contextPath}/reglements">

        <input type="hidden" name="idFacture"
               value="${facture.idFacture}">

        <label>Date du règlement</label><br>
        <input type="date"
               name="dateReglement"
               value="${dateSaisie}"
               required>
        <br><br>

        <label>Montant</label><br>
        <input type="number"
               name="montant"
               min="0.001"
               max="${resteAPayer}"
               step="0.001"
               placeholder="Exemple : 150.000"
               required>
        <br><br>

        <label>Mode de paiement</label><br>
        <select name="modePaiement" required>
            <option value="">-- Choisir un mode --</option>
            <option value="ESPECES">Espèces</option>
            <option value="CHEQUE">Chèque</option>
            <option value="VIREMENT">Virement</option>
            <option value="CARTE">Carte bancaire</option>
        </select>
        <br><br>

        <label>Référence (facultatif)</label><br>
        <input type="text"
               name="reference"
               maxlength="100"
               placeholder="Numéro de chèque ou référence">
        <br><br>

        <label>Observation (facultatif)</label><br>
        <textarea name="observation"
                  rows="3"
                  maxlength="500"
                  placeholder="Remarque éventuelle"></textarea>
        <br><br>

        <button type="submit">Enregistrer le règlement</button>
    </form>

</c:if>

<c:if test="${facture.statut eq 'ANNULEE'}">
    <p class="erreur">
        Cette facture est annulée. Aucun règlement ne peut être enregistré.
    </p>
</c:if>

<c:if test="${facture.statut eq 'REGLEE' or resteAPayer le 0}">
    <p class="succes">
        Cette facture est entièrement réglée.
    </p>
</c:if>

<h3>Historique des règlements</h3>

<table>
    <tr>
        <th>Date</th>
        <th>Montant</th>
        <th>Mode de paiement</th>
        <th>Référence</th>
        <th>Observation</th>
    </tr>

    <c:forEach var="r" items="${reglements}">
        <tr>
            <td>${r.dateReglement}</td>
            <td><strong>${r.montant}</strong></td>
            <td><c:out value="${r.modePaiement}"/></td>
            <td><c:out value="${r.reference}"/></td>
            <td><c:out value="${r.observation}"/></td>
        </tr>
    </c:forEach>

    <c:if test="${empty reglements}">
        <tr>
            <td colspan="5">Aucun règlement enregistré pour cette facture.</td>
        </tr>
    </c:if>
</table>

<p>
    <a href="${pageContext.request.contextPath}/reglements">
        &larr; Retour à la liste des règlements
    </a>
</p>

<%@ include file="/WEB-INF/includes/footer.jsp" %>

