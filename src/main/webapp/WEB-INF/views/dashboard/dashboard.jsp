
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html" pageEncoding="UTF-8" %>

<c:set var="titrePage" value="Tableau de bord"/>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<div class="dashboard-header">
    <div>
        <h1>Tableau de bord</h1>
        <p>
            Bienvenue
            <strong><c:out value="${user.prenom} ${user.nom}"/></strong>.
            Voici un aperçu de votre activité.
        </p>
    </div>

    <span class="role-label">
        <c:out value="${user.role}"/>
    </span>
</div>

<%-- ACTIVITE COMMERCIALE --%>
<c:if test="${user.role == 'ADMIN' or user.role == 'COMMERCIAL'}">

    <section class="dashboard-section">
        <h2>Activité commerciale</h2>

        <div class="dashboard-grid">

            <a class="dashboard-card" href="${pageContext.request.contextPath}/clients">
                <span class="card-label">Clients actifs</span>
                <strong class="card-number">${stats.clientsActifs}</strong>
                <span class="card-link">Voir les clients →</span>
            </a>

            <a class="dashboard-card" href="${pageContext.request.contextPath}/produits">
                <span class="card-label">Produits actifs</span>
                <strong class="card-number">${stats.produitsActifs}</strong>
                <span class="card-link">Voir les produits →</span>
            </a>

            <a class="dashboard-card" href="${pageContext.request.contextPath}/commandes">
                <span class="card-label">Total des commandes</span>
                <strong class="card-number">${stats.commandesTotal}</strong>
                <span class="card-link">Voir les commandes →</span>
            </a>

            <a class="dashboard-card" href="${pageContext.request.contextPath}/commandes">
                <span class="card-label">Commandes en cours</span>
                <strong class="card-number">${stats.commandesEnCours}</strong>
                <span class="card-link">Consulter →</span>
            </a>

        </div>
    </section>

</c:if>

<%-- GESTION DU STOCK ET DES LIVRAISONS --%>
<c:if test="${user.role == 'ADMIN' or user.role == 'MAGASINIER'}">

    <section class="dashboard-section">
        <h2>Gestion du stock et des livraisons</h2>

        <div class="dashboard-grid">

            <c:if test="${user.role == 'MAGASINIER'}">
                <a class="dashboard-card" href="${pageContext.request.contextPath}/produits">
                    <span class="card-label">Produits actifs</span>
                    <strong class="card-number">${stats.produitsActifs}</strong>
                    <span class="card-link">Voir les produits →</span>
                </a>

                <a class="dashboard-card" href="${pageContext.request.contextPath}/commandes">
                    <span class="card-label">Commandes en cours</span>
                    <strong class="card-number">${stats.commandesEnCours}</strong>
                    <span class="card-link">Voir les commandes →</span>
                </a>
            </c:if>

            <a class="dashboard-card warning-card" href="${pageContext.request.contextPath}/produits">
                <span class="card-label">Produits en stock faible</span>
                <strong class="card-number">${stats.produitsStockFaible}</strong>
                <span class="card-link">Seuil : 5 unités ou moins</span>
            </a>

            <a class="dashboard-card" href="${pageContext.request.contextPath}/livraisons">
                <span class="card-label">Bons de livraison émis</span>
                <strong class="card-number">${stats.livraisonsEmises}</strong>
                <span class="card-link">Voir les livraisons →</span>
            </a>

        </div>
    </section>

</c:if>

<%-- SITUATION FINANCIERE --%>
<c:if test="${user.role == 'ADMIN' or user.role == 'COMPTABLE'}">

    <section class="dashboard-section">
        <h2>Situation financière</h2>

        <div class="dashboard-grid">

            <a class="dashboard-card" href="${pageContext.request.contextPath}/factures">
                <span class="card-label">Factures non réglées ou partielles</span>
                <strong class="card-number">${stats.facturesEnAttente}</strong>
                <span class="card-link">Voir les factures →</span>
            </a>
            
            <a class="dashboard-card" href="${pageContext.request.contextPath}/factures">
                <span class="card-label">Total facturé (TTC)</span>
                <strong class="card-number money-number">
                    <c:out value="${stats.totalFacture}"/> TND
                </strong>
                <span class="card-link">Voir les factures →</span>
            </a>    
                
            <a class="dashboard-card" href="${pageContext.request.contextPath}/reglements">
                <span class="card-label">Total encaissé</span>
                <strong class="card-number money-number">
                    <c:out value="${stats.totalEncaisse}"/> TND
                </strong>
                <span class="card-link">Voir les règlements →</span>
            </a>
  

            <a class="dashboard-card" href="${pageContext.request.contextPath}/reglements">
                <span class="card-label">Reste à encaisser</span>
                <strong class="card-number money-number">
                    <c:out value="${stats.resteAEncaisser}"/> TND
                </strong>
                <span class="card-link">Suivre les paiements →</span>
            </a>

        </div>
    </section>

</c:if>

<div class="dashboard-note">
    <strong>Information :</strong>
    Les indicateurs sont calculés automatiquement à partir des données
    enregistrées dans l'application.
</div>

<%@ include file="/WEB-INF/includes/footer.jsp" %>
