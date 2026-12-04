
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<c:set var="titrePage" value="Commandes"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<h1>Commandes</h1>

<form method="get" action="${pageContext.request.contextPath}/commandes">
    <select name="client">
        <option value="0">Tous les clients</option>
        <c:forEach var="cl" items="${clients}">
            <option value="${cl.idClient}" ${cl.idClient == fClient ? 'selected' : ''}>
                <c:out value="${cl.raisonSociale}"/>
            </option>
        </c:forEach>
    </select>
    <input type="date" name="date" value="${fDate}">
    <select name="statut">
        <option value="">Tous les statuts</option>
        <c:forEach var="s" items="BROUILLON,VALIDEE,PARTIELLEMENT_LIVREE,LIVREE,ANNULEE">
            <option value="${s}" ${s == fStatut ? 'selected' : ''}>${s}</option>
        </c:forEach>
    </select>
    <button type="submit">Rechercher</button>
    <c:if test="${user.role == 'ADMIN' or user.role == 'COMMERCIAL'}">
        <h3>Factures</h3>
<c:forEach var="f" items="${factures}">
    <c:choose>
        <c:when test="${user.role == 'ADMIN' or user.role == 'COMPTABLE'}">
            <a href="${pageContext.request.contextPath}/factures?action=detail&id=${f.idFacture}"><c:out value="${f.numero}"/></a>
        </c:when>
        <c:otherwise><c:out value="${f.numero}"/></c:otherwise>
    </c:choose>
    (${f.statut}) &nbsp;
</c:forEach>
<c:if test="${empty factures}">Aucune facture.</c:if>
        <a class="btn" href="${pageContext.request.contextPath}/commandes?action=new">+ Nouvelle commande</a>
    </c:if>
</form>
<br>

<table>
    <tr><th>Numéro</th><th>Date</th><th>Client</th><th>Statut</th><th></th></tr>
    <c:forEach var="cmd" items="${commandes}">
        <tr>
            <td><c:out value="${cmd.numero}"/></td>
            <td>${cmd.dateCommande}</td>
            <td><c:out value="${cmd.clientNom}"/></td>
            <td><span class="badge">${cmd.statut}</span></td>
            <td><a href="${pageContext.request.contextPath}/commandes?action=detail&id=${cmd.idCommande}">Détail</a></td>
        </tr>
    </c:forEach>
    <c:if test="${empty commandes}">
        <tr><td colspan="5">Aucune commande trouvée.</td></tr>
    </c:if>
</table>

<%@ include file="/WEB-INF/includes/footer.jsp" %>