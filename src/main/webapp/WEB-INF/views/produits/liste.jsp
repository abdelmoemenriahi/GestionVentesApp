<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<c:set var="titrePage" value="Produits"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<h1>Produits</h1>

<form method="get" action="${pageContext.request.contextPath}/produits">
    <input type="text" name="q" value="<c:out value='${q}'/>" placeholder="Référence ou désignation">
    <button type="submit">Rechercher</button>
    <a class="btn" href="${pageContext.request.contextPath}/produits?action=new">+ Nouveau produit</a>
</form>
<br>

<table>
    <tr>
        <th>Référence</th><th>Désignation</th><th>Prix HT</th><th>TVA %</th>
        <th>Prix TTC</th><th>Stock</th><th>Disponibilité</th><th>Statut</th><th>Actions</th>
    </tr>
    <c:forEach var="p" items="${produits}">
        <tr>
            <td><c:out value="${p.reference}"/></td>
            <td><c:out value="${p.designation}"/></td>
            <td>${p.prixHt}</td>
            <td>${p.tauxTva}</td>
            <td>${p.prixTtc}</td>
            <td>${p.quantiteStock}</td>
            <td><span class="badge">${p.quantiteStock > 0 ? 'Disponible' : 'Rupture'}</span></td>
            <td><span class="badge">${p.actif ? 'Actif' : 'Inactif'}</span></td>
            <td>
                <a href="${pageContext.request.contextPath}/produits?action=edit&id=${p.idProduit}">Modifier</a>
                <form method="post" action="${pageContext.request.contextPath}/produits" style="display:inline">
                    <input type="hidden" name="action" value="toggle">
                    <input type="hidden" name="id" value="${p.idProduit}">
                    <input type="hidden" name="actif" value="${p.actif ? '0' : '1'}">
                    <button type="submit">${p.actif ? 'Désactiver' : 'Activer'}</button>
                </form>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty produits}">
        <tr><td colspan="9">Aucun produit trouvé.</td></tr>
    </c:if>
</table>

<%@ include file="/WEB-INF/includes/footer.jsp" %>
