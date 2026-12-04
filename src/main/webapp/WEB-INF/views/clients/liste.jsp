
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<c:set var="titrePage" value="Clients"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<h1>Clients</h1>

<form method="get" action="${pageContext.request.contextPath}/clients">
    <input type="text" name="q" value="<c:out value='${q}'/>" placeholder="Nom, email, identifiant fiscal">
    <button type="submit">Rechercher</button>
    <a class="btn" href="${pageContext.request.contextPath}/clients?action=new">+ Nouveau client</a>
</form>
<br>

<table>
    <tr>
        <th>Raison sociale</th><th>Téléphone</th><th>Email</th>
        <th>Identifiant fiscal</th><th>Statut</th><th>Actions</th>
    </tr>
    <c:forEach var="cl" items="${clients}">
        <tr>
            <td><c:out value="${cl.raisonSociale}"/></td>
            <td><c:out value="${cl.telephone}"/></td>
            <td><c:out value="${cl.email}"/></td>
            <td><c:out value="${cl.identifiantFiscal}"/></td>
            <td><span class="badge">${cl.actif ? 'Actif' : 'Inactif'}</span></td>
            <td>
                <a href="${pageContext.request.contextPath}/clients?action=historique&id=${cl.idClient}">Historique</a>
                <a href="${pageContext.request.contextPath}/clients?action=edit&id=${cl.idClient}">Modifier</a>
                <form method="post" action="${pageContext.request.contextPath}/clients" style="display:inline">
                    <input type="hidden" name="action" value="toggle">
                    <input type="hidden" name="id" value="${cl.idClient}">
                    <input type="hidden" name="actif" value="${cl.actif ? '0' : '1'}">
                    <button type="submit">${cl.actif ? 'Désactiver' : 'Activer'}</button>
                </form>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty clients}">
        <tr><td colspan="6">Aucun client trouvé.</td></tr>
    </c:if>
</table>

<%@ include file="/WEB-INF/includes/footer.jsp" %>