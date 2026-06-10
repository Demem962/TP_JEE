<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Catégories"/>
<jsp:include page="../header.jsp"/>

<div class="page-header">
    <h1>Mes catégories</h1>
</div>

<c:if test="${param.succes eq '1'}"><div class="alert alert-success">Opération réussie.</div></c:if>
<c:if test="${not empty erreur}"><div class="alert alert-error">${erreur}</div></c:if>

<!-- Ajouter -->
<div class="form-card">
    <h3>Nouvelle catégorie</h3>
    <form method="post" action="${pageContext.request.contextPath}/categories/ajouter" class="form-inline">
        <input type="text" name="nom" placeholder="Nom de la catégorie" required>
        <button type="submit" class="btn btn-primary">Ajouter</button>
    </form>
</div>

<!-- Liste -->
<div class="table-wrapper">
    <table class="table">
        <thead>
            <tr><th>Nom</th><th>Actions</th></tr>
        </thead>
        <tbody>
        <c:forEach var="cat" items="${categories}">
            <tr>
                <td>${cat.nom}</td>
                <td class="actions">
                    <!-- Renommer -->
                    <button class="btn btn-sm btn-secondary" onclick="toggleRenommer(${cat.id})"> Renommer</button>
                    <!-- Supprimer -->
                    <button class="btn btn-sm btn-danger" onclick="toggleSupprimer(${cat.id})"> Supprimer</button>
                </td>
            </tr>
            <!-- Formulaire renommer (caché) -->
            <tr id="form-renommer-${cat.id}" style="display:none">
                <td colspan="2">
                    <form method="post" action="${pageContext.request.contextPath}/categories/renommer" class="form-inline">
                        <input type="hidden" name="id" value="${cat.id}">
                        <input type="text" name="nouveauNom" value="${cat.nom}" required>
                        <button type="submit" class="btn btn-primary btn-sm">Sauvegarder</button>
                        <button type="button" class="btn btn-outline btn-sm" onclick="toggleRenommer(${cat.id})">Annuler</button>
                    </form>
                </td>
            </tr>
            <!-- Formulaire supprimer avec reclassement (caché) -->
            <tr id="form-supprimer-${cat.id}" style="display:none">
                <td colspan="2" class="alert alert-warning">
                    <form method="post" action="${pageContext.request.contextPath}/categories/supprimer">
                        <input type="hidden" name="id" value="${cat.id}">
                        <p>Si des dépenses utilisent cette catégorie, reclassez-les vers :</p>
                        <select name="reclasserVersId">
                            <option value="">-- Aucune (supprimer uniquement si vide) --</option>
                            <c:forEach var="other" items="${categories}">
                                <c:if test="${other.id != cat.id}">
                                    <option value="${other.id}">${other.nom}</option>
                                </c:if>
                            </c:forEach>
                        </select>
                        <button type="submit" class="btn btn-danger btn-sm">Confirmer la suppression</button>
                        <button type="button" class="btn btn-outline btn-sm" onclick="toggleSupprimer(${cat.id})">Annuler</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
<script>
function toggleRenommer(id)  { toggle('form-renommer-' + id); }
function toggleSupprimer(id) { toggle('form-supprimer-' + id); }
function toggle(id) {
    var el = document.getElementById(id);
    el.style.display = el.style.display === 'none' ? '' : 'none';
}
</script>
<jsp:include page="../footer.jsp"/>
