
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<c:set var="titrePage" value="Produit"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<h1>${produit.idProduit == 0 ? 'Nouveau produit' : 'Modifier le produit'}</h1>

<c:forEach var="e" items="${erreurs}">
    <p class="erreur"><c:out value="${e}"/></p>
</c:forEach>

<form method="post" action="${pageContext.request.contextPath}/produits">
    <input type="hidden" name="action" value="save">
    <input type="hidden" name="id" value="${produit.idProduit}">

    <label>Référence *</label><br>
    <input type="text" name="reference" value="<c:out value='${produit.reference}'/>"><br>

    <label>Désignation *</label><br>
    <input type="text" name="designation" size="40" value="<c:out value='${produit.designation}'/>"><br>

    <label>Prix unitaire HT *</label><br>
    <input type="text" name="prixHt" value="${produit.prixHt}"><br>

    <label>Taux de TVA (%) *</label><br>
    <input type="text" name="tauxTva" value="${produit.tauxTva}"><br>

    <label>Quantité en stock *</label><br>
    <input type="text" name="quantiteStock" value="${produit.quantiteStock}"><br><br>

    <button type="submit">Enregistrer</button>
    <a href="${pageContext.request.contextPath}/produits">Annuler</a>
</form>

<%@ include file="/WEB-INF/includes/footer.jsp" %>