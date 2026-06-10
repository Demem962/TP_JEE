<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Mes dépenses"/>
<jsp:include page="../header.jsp"/>

<div class="page-header">
    <h1>Mes dépenses</h1>
    <a href="${pageContext.request.contextPath}/depenses/nouveau" class="btn btn-primary">+ Ajouter</a>
</div>

<c:if test="${param.succes eq 'ajout'}"><div class="alert alert-success">Dépense ajoutée.</div></c:if>
<c:if test="${param.succes eq 'modif'}"><div class="alert alert-success">Dépense modifiée.</div></c:if>
<c:if test="${param.succes eq 'suppression'}"><div class="alert alert-success">Dépense supprimée.</div></c:if>
<c:if test="${not empty erreur}"><div class="alert alert-error">${erreur}</div></c:if>

<!-- Filtres -->
<form method="get" action="${pageContext.request.contextPath}/depenses" class="filter-form">
    <div class="filter-grid">
        <div class="form-group">
            <label>Mot-clé</label>
            <input type="text" name="motCle" value="${filtre.motCle()}">
        </div>
        <div class="form-group">
            <label>Du</label>
            <input type="date" name="debut" value="${filtre.debut()}">
        </div>
        <div class="form-group">
            <label>Au</label>
            <input type="date" name="fin" value="${filtre.fin()}">
        </div>
        <div class="form-group">
            <label>Catégorie</label>
            <select name="categorieId">
                <option value="">Toutes</option>
                <c:forEach var="cat" items="${categories}">
                    <option value="${cat.id}" ${filtre.categorieId() == cat.id ? 'selected' : ''}>${cat.nom}</option>
                </c:forEach>
            </select>
        </div>
        <div class="form-group">
            <label>Montant min</label>
            <input type="number" name="montantMin" value="${filtre.montantMin()}" step="0.01">
        </div>
        <div class="form-group">
            <label>Montant max</label>
            <input type="number" name="montantMax" value="${filtre.montantMax()}" step="0.01">
        </div>
        <div class="form-group">
            <label>Trier par</label>
            <select name="tri">
                <option value="date"    ${filtre.tri() eq 'date'    ? 'selected' : ''}>Date</option>
                <option value="montant" ${filtre.tri() eq 'montant' ? 'selected' : ''}>Montant</option>
            </select>
        </div>
        <div class="form-group">
            <label>Ordre</label>
            <select name="ordre">
                <option value="DESC" ${filtre.ordre() eq 'DESC' ? 'selected' : ''}>Décroissant</option>
                <option value="ASC"  ${filtre.ordre() eq 'ASC'  ? 'selected' : ''}>Croissant</option>
            </select>
        </div>
    </div>
    <button type="submit" class="btn btn-secondary">Filtrer</button>
    <a href="${pageContext.request.contextPath}/depenses" class="btn btn-outline">Réinitialiser</a>
</form>

<!-- Tableau -->
<div class="table-wrapper">
    <table class="table">
        <thead>
            <tr>
                <th>Date</th>
                <th>Description</th>
                <th>Catégorie</th>
                <th>Moyen</th>
                <th class="text-right">Montant</th>
                <th>Actions</th>
            </tr>
        </thead>
        <tbody>
        <c:choose>
            <c:when test="${empty depenses}">
                <tr><td colspan="6" class="text-center">Aucune dépense trouvée.</td></tr>
            </c:when>
            <c:otherwise>
                <c:forEach var="d" items="${depenses}">
                <tr>
                    <td>${d.dateDepense}</td>
                    <td>${d.description}</td>
                    <td><span class="badge">${d.categorieNom}</span></td>
                    <td>${d.moyenPaiement}</td>
                    <td class="text-right montant">
                        <fmt:formatNumber value="${d.montant}" maxFractionDigits="0"/>
                        ${sessionScope.utilisateur.devise}
                    </td>
                    <td class="actions">
                        <a href="${pageContext.request.contextPath}/depenses/modifier?id=${d.id}" class="btn btn-sm btn-secondary">✏️</a>
                        <a href="${pageContext.request.contextPath}/depenses/supprimer?id=${d.id}"
                           class="btn btn-sm btn-danger"
                           onclick="return confirm('Supprimer cette dépense ?')">🗑️</a>
                    </td>
                </tr>
                </c:forEach>
            </c:otherwise>
        </c:choose>
        </tbody>
    </table>
</div>

<!-- Pagination -->
<c:if test="${totalPages > 1}">
<div class="pagination">
    <c:forEach begin="1" end="${totalPages}" var="p">
        <a href="?page=${p}&taille=${filtre.taille()}&motCle=${filtre.motCle()}&tri=${filtre.tri()}&ordre=${filtre.ordre()}"
           class="page-link ${p == page ? 'active' : ''}">${p}</a>
    </c:forEach>
</div>
</c:if>
<p class="total-count">${totalItems} dépense(s) trouvée(s)</p>

<jsp:include page="../footer.jsp"/>
