<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<c:set var="titrePage" value="Utilisateurs"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<h1>Gestion des utilisateurs</h1>

<c:if test="${not empty erreur}">
    <p class="erreur"><c:out value="${erreur}"/></p>
</c:if>

<p>
    <a class="btn" href="${pageContext.request.contextPath}/admin/utilisateurs?action=new">
        + Nouvel utilisateur
    </a>
</p>

<table>
    <tr>
        <th>Nom</th><th>Prénom</th><th>Email</th>
        <th>Rôle</th><th>Statut</th><th>Actions</th>
    </tr>
    <c:forEach var="u" items="${utilisateurs}">
        <tr>
            <td><c:out value="${u.nom}"/></td>
            <td><c:out value="${u.prenom}"/></td>
            <td><c:out value="${u.email}"/></td>
            <td><span class="badge">${u.role}</span></td>
            <td><span class="badge">${u.actif ? 'Actif' : 'Inactif'}</span></td>
            <td>
                <a href="${pageContext.request.contextPath}/admin/utilisateurs?action=edit&id=${u.idUtilisateur}">Modifier</a>

                <c:if test="${u.idUtilisateur != user.idUtilisateur}">
                    <form method="post" action="${pageContext.request.contextPath}/admin/utilisateurs" style="display:inline">
                        <input type="hidden" name="action" value="toggle">
                        <input type="hidden" name="id" value="${u.idUtilisateur}">
                        <input type="hidden" name="actif" value="${u.actif ? '0' : '1'}">
                        <button type="submit">${u.actif ? 'Désactiver' : 'Activer'}</button>
                    </form>
                </c:if>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty utilisateurs}">
        <tr><td colspan="6">Aucun utilisateur.</td></tr>
    </c:if>
</table>

<%@ include file="/WEB-INF/includes/footer.jsp" %>
