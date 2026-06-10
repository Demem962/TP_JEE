<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="estModif" value="${depense != null && depense.id > 0}"/>
<c:set var="pageTitle" value="${estModif ? 'Modifier' : 'Ajouter'} une dépense"/>
<jsp:include page="../header.jsp"/>

<div class="page-header">
    <h1>${estModif ? 'Modifier' : 'Ajouter'} une dépense</h1>
</div>

<c:if test="${not empty erreur}">
    <div class="alert alert-error">${erreur}</div>
</c:if>

<form method="post"
      action="${pageContext.request.contextPath}/depenses/${estModif ? 'modifier' : 'nouveau'}"
      class="form-card">

    <c:if test="${estModif}">
        <input type="hidden" name="id" value="${depense.id}">
    </c:if>

    <div class="form-row">
        <div class="form-group">
            <label for="montant">Montant * (${sessionScope.utilisateur.devise})</label>
            <input type="number" id="montant" name="montant" step="0.01" min="0.01" required
                   value="${depense.montant}">
        </div>
        <div class="form-group">
            <label for="dateDepense">Date *</label>
            <input type="date" id="dateDepense" name="dateDepense" required
                   value="${depense.dateDepense != null ? depense.dateDepense : java.time.LocalDate.now()}">
        </div>
    </div>

    <div class="form-group">
        <label for="description">Description *</label>
        <input type="text" id="description" name="description" required
               value="${depense.description}">
    </div>

    <div class="form-row">
        <div class="form-group">
            <label for="categorieId">Catégorie *</label>
            <select id="categorieId" name="categorieId" required>
                <option value="">-- Choisir --</option>
                <c:forEach var="cat" items="${categories}">
                    <option value="${cat.id}" ${depense.categorieId == cat.id ? 'selected' : ''}>${cat.nom}</option>
                </c:forEach>
            </select>
        </div>
        <div class="form-group">
            <label for="moyenPaiement">Moyen de paiement</label>
            <select id="moyenPaiement" name="moyenPaiement">
                <option value="">-- Aucun --</option>
                <option value="CARTE"    ${depense.moyenPaiement eq 'CARTE'    ? 'selected' : ''}>💳 Carte</option>
                <option value="ESPECES"  ${depense.moyenPaiement eq 'ESPECES'  ? 'selected' : ''}>💵 Espèces</option>
                <option value="VIREMENT" ${depense.moyenPaiement eq 'VIREMENT' ? 'selected' : ''}>🏦 Virement</option>
                <option value="AUTRE"    ${depense.moyenPaiement eq 'AUTRE'    ? 'selected' : ''}>Autre</option>
            </select>
        </div>
    </div>

    <div class="form-group">
        <label for="lieu">Lieu (optionnel)</label>
        <input type="text" id="lieu" name="lieu" value="${depense.lieu}">
    </div>

    <div class="form-actions">
        <button type="submit" class="btn btn-primary">${estModif ? 'Enregistrer les modifications' : 'Ajouter la dépense'}</button>
        <a href="${pageContext.request.contextPath}/depenses" class="btn btn-outline">Annuler</a>
    </div>
</form>

<jsp:include page="../footer.jsp"/>
