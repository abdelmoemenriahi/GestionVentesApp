<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<c:set var="titrePage" value="Nouveau BL"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<h1>Nouveau bon de livraison</h1>
<p>Commande <strong><c:out value="${commande.numero}"/></strong> -
   Client : <c:out value="${commande.clientNom}"/> -
   Statut : <span class="badge">${commande.statut}</span></p>

<c:if test="${not empty erreur}"><p class="erreur"><c:out value="${erreur}"/></p></c:if>

<form method="post" action="${pageContext.request.contextPath}/livraisons">
    <input type="hidden" name="idCommande" value="${commande.idCommande}">

    <label>Date du BL</label>
    <input type="date" name="date" value="${dateSaisie}"><br><br>

    <table>
        <tr>
            <th>Référence</th><th>Désignation</th><th>Commandé</th>
            <th>Déjà livré</th><th>Reste à livrer</th><th>Stock</th><th>Livrer maintenant</th>
        </tr>
        <c:forEach var="l" items="${lignes}">
            <tr>
                <td><c:out value="${l.reference}"/></td>
                <td><c:out value="${l.designation}"/></td>
                <td>${l.quantiteCommandee}</td>
                <td>${l.quantiteLivree}</td>
                <td>${l.reste}</td>
                <td>${l.stock}</td>
                <td>
                    <c:choose>
                        <c:when test="${l.reste > 0}">
                            <input type="text" size="5" name="qte_${l.idLigneCommande}"
                                   value="<c:out value='${saisies[l.idLigneCommande]}'/>">
                        </c:when>
                        <c:otherwise>-</c:otherwise>
                    </c:choose>
                </td>
            </tr>
        </c:forEach>
    </table>
    <br>
    <button type="submit">Établir le BL</button>
    <a href="${pageContext.request.contextPath}/livraisons">Annuler</a>
</form>

<%@ include file="/WEB-INF/includes/footer.jsp" %>
