<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<c:set var="titrePage" value="Commande ${commande.numero}"/>
<c:set var="peutModifier" value="${user.role == 'ADMIN' or user.role == 'COMMERCIAL'}"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<h1>Commande <c:out value="${commande.numero}"/></h1>
<p>
    Client : <strong><c:out value="${commande.clientNom}"/></strong> |
    Date : ${commande.dateCommande} |
    Statut : <span class="badge">${commande.statut}</span>
</p>

<c:if test="${not empty erreur}"><p class="erreur"><c:out value="${erreur}"/></p></c:if>

<table>
    <tr>
        <th>Référence</th><th>Désignation</th><th>Qté</th><th>Prix unit. HT</th>
        <th>TVA %</th><th>Montant HT</th><th>Montant TTC</th>
        <th>Livré</th><th>Reste</th><th></th>
    </tr>
    <c:forEach var="l" items="${commande.lignes}">
        <tr>
            <td><c:out value="${l.reference}"/></td>
            <td><c:out value="${l.designation}"/></td>
            <td>${l.quantite}</td>
            <td>${l.prixUnitaireHt}</td>
            <td>${l.tauxTva}</td>
            <td>${l.montantHt}</td>
            <td>${l.montantTtc}</td>
            <td>${l.quantiteLivree}</td>
            <td>${l.resteALivrer}</td>
            <td>
                <c:if test="${peutModifier and commande.statut == 'BROUILLON'}">
                    <form method="post" action="${pageContext.request.contextPath}/commandes" style="display:inline">
                        <input type="hidden" name="action" value="supprimerLigne">
                        <input type="hidden" name="id" value="${commande.idCommande}">
                        <input type="hidden" name="idLigne" value="${l.idLigne}">
                        <button type="submit">Retirer</button>
                    </form>
                </c:if>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty commande.lignes}">
        <tr><td colspan="10">Aucune ligne.</td></tr>
    </c:if>
    <tr><th colspan="5">Total HT</th><th colspan="5">${commande.totalHt}</th></tr>
    <tr><th colspan="5">Total TVA</th><th colspan="5">${commande.totalTva}</th></tr>
    <tr><th colspan="5">Total TTC</th><th colspan="5">${commande.totalTtc}</th></tr>
</table>
<br>

<c:if test="${peutModifier and commande.statut == 'BROUILLON'}">
    <h3>Ajouter une ligne</h3>
    <form method="post" action="${pageContext.request.contextPath}/commandes">
        <input type="hidden" name="action" value="ajouterLigne">
        <input type="hidden" name="id" value="${commande.idCommande}">
        <select name="idProduit">
            <c:forEach var="p" items="${produits}">
                <option value="${p.idProduit}">
                    <c:out value="${p.reference} - ${p.designation}"/> (${p.prixHt} HT, stock ${p.quantiteStock})
                </option>
            </c:forEach>
        </select>
        Quantité : <input type="text" name="quantite" size="5" value="1">
        <button type="submit">Ajouter</button>
    </form>
    <br>
    <form method="post" action="${pageContext.request.contextPath}/commandes" style="display:inline">
        <input type="hidden" name="action" value="valider">
        <input type="hidden" name="id" value="${commande.idCommande}">
        <button type="submit">Valider la commande</button>
    </form>
</c:if>

<c:if test="${peutModifier and (commande.statut == 'BROUILLON' or commande.statut == 'VALIDEE')}">
    <form method="post" action="${pageContext.request.contextPath}/commandes" style="display:inline">
        <input type="hidden" name="action" value="annuler">
        <input type="hidden" name="id" value="${commande.idCommande}">
        <button type="submit">Annuler la commande</button>
    </form>
</c:if>

<h3>Bons de livraison</h3>
<c:forEach var="b" items="${livraisons}">
    <a href="${pageContext.request.contextPath}/livraisons?action=detail&id=${b.idBl}"><c:out value="${b.numero}"/></a>
    (${b.dateBl}) &nbsp;
</c:forEach>
<c:if test="${empty livraisons}">Aucun BL.</c:if>

<c:if test="${(user.role == 'ADMIN' or user.role == 'MAGASINIER') and (commande.statut == 'VALIDEE' or commande.statut == 'PARTIELLEMENT_LIVREE')}">
    <p><a class="btn" href="${pageContext.request.contextPath}/livraisons?action=new&idCommande=${commande.idCommande}">Établir un BL</a></p>
</c:if>

<p><a href="${pageContext.request.contextPath}/commandes">&larr; Retour à la liste</a></p>

<%@ include file="/WEB-INF/includes/footer.jsp" %>