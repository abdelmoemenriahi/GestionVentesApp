

<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<c:set var="titrePage" value="Nouvelle facture"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<h1>Nouvelle facture</h1>

<c:if test="${not empty erreur}">
    <p class="erreur"><c:out value="${erreur}"/></p>
</c:if>

<h3>1. Sélectionner un client</h3>

<form method="get" action="${pageContext.request.contextPath}/factures">
    <input type="hidden" name="action" value="new">

    <label>Client</label>
    <select name="client" required>
        <option value="">-- Choisir un client --</option>
        <c:forEach var="cl" items="${clients}">
            <option value="${cl.idClient}"
                ${cl.idClient == clientSaisi ? 'selected' : ''}>
                <c:out value="${cl.raisonSociale}"/>
            </option>
        </c:forEach>
    </select>

    <button type="submit">Afficher les livraisons à facturer</button>
</form>

<c:if test="${clientSaisi > 0}">
    <h3>2. Sélectionner les quantités à facturer</h3>

    <c:choose>
        <c:when test="${not empty lignes}">
            <form method="post" action="${pageContext.request.contextPath}/factures">

                <input type="hidden" name="idClient" value="${clientSaisi}">

                <label>Date de facture</label>
                <input type="date" name="date" value="${dateSaisie}" required>
                <br><br>

                <table>
                    <tr>
                        <th>BL</th>
                        <th>Date BL</th>
                        <th>Référence</th>
                        <th>Désignation</th>
                        <th>Livrée</th>
                        <th>Déjà facturée</th>
                        <th>Reste à facturer</th>
                        <th>Prix HT</th>
                        <th>TVA %</th>
                        <th>Quantité à facturer</th>
                    </tr>

                    <c:forEach var="l" items="${lignes}">
                        <tr>
                            <td><c:out value="${l.numeroBl}"/></td>
                            <td>${l.dateBl}</td>
                            <td><c:out value="${l.reference}"/></td>
                            <td><c:out value="${l.designation}"/></td>
                            <td>${l.quantiteLivree}</td>
                            <td>${l.quantiteFacturee}</td>
                            <td><strong>${l.reste}</strong></td>
                            <td>${l.prixUnitaireHt}</td>
                            <td>${l.tauxTva}</td>
                            <td>
                                <input type="number"
                                       name="qte_${l.idLigneBl}"
                                       min="0"
                                       max="${l.reste}"
                                       value="<c:out value='${saisies[l.idLigneBl]}'/>"
                                       placeholder="0"
                                       style="width:80px">
                            </td>
                        </tr>
                    </c:forEach>
                </table>

                <br>
                <button type="submit">Créer la facture</button>
                <a href="${pageContext.request.contextPath}/factures">Annuler</a>
            </form>
        </c:when>

        <c:otherwise>
            <p>Aucune quantité livrée disponible pour ce client.</p>
        </c:otherwise>
    </c:choose>
</c:if>

<p>
    <a href="${pageContext.request.contextPath}/factures">
        &larr; Retour aux factures
    </a>
</p>

<%@ include file="/WEB-INF/includes/footer.jsp" %>
