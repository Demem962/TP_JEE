<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Mon profil"/>
<jsp:include page="header.jsp"/>

<div class="page-header"><h1>Mon profil</h1></div>

<c:if test="${not empty succes}"><div class="alert alert-success">${succes}</div></c:if>
<c:if test="${not empty erreur}"><div class="alert alert-error">${erreur}</div></c:if>

<div class="form-card">
    <h3>Informations générales</h3>
    <form method="post" action="${pageContext.request.contextPath}/profil">
        <input type="hidden" name="action" value="profil">
        <div class="form-group">
            <label>Nom d'affichage</label>
            <input type="text" name="nomAffichage" value="${sessionScope.utilisateur.nomAffichage}" required>
        </div>
        <div class="form-group">
            <label>Devise</label>
            <select name="devise">
                <option value="CFA"  ${sessionScope.utilisateur.devise eq 'CFA'  ? 'selected' : ''}>CFA</option>
                <option value="EUR"  ${sessionScope.utilisateur.devise eq 'EUR'  ? 'selected' : ''}>EUR €</option>
                <option value="USD"  ${sessionScope.utilisateur.devise eq 'USD'  ? 'selected' : ''}>USD $</option>
                <option value="MAD"  ${sessionScope.utilisateur.devise eq 'MAD'  ? 'selected' : ''}>MAD</option>
            </select>
        </div>
        <div class="form-group">
            <label>Email</label>
            <input type="email" value="${sessionScope.utilisateur.email}" disabled>
        </div>
        <button type="submit" class="btn btn-primary">Mettre à jour</button>
    </form>
</div>

<div class="form-card">
    <h3>Changer le mot de passe</h3>
    <form method="post" action="${pageContext.request.contextPath}/profil">
        <input type="hidden" name="action" value="mdp">
        <div class="form-group">
            <label>Mot de passe actuel</label>
            <input type="password" name="ancienMdp" required>
        </div>
        <div class="form-group">
            <label>Nouveau mot de passe</label>
            <input type="password" name="nouveauMdp" required minlength="6">
        </div>
        <div class="form-group">
            <label>Confirmer le nouveau mot de passe</label>
            <input type="password" name="confirmMdp" required>
        </div>
        <button type="submit" class="btn btn-primary">Modifier le mot de passe</button>
    </form>
</div>

<jsp:include page="footer.jsp"/>
