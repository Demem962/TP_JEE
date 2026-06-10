<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Tableau de bord"/>
<jsp:include page="header.jsp"/>

<div class="page-header">
    <h1>Tableau de bord</h1>
</div>

<!-- Filtre période -->
<form method="get" action="${pageContext.request.contextPath}/dashboard" class="filter-form">
    <div class="form-inline">
        <label>Du : <input type="date" name="debut" value="${debut}"></label>
        <label>Au : <input type="date" name="fin"   value="${fin}"></label>
        <button type="submit" class="btn btn-secondary">Actualiser</button>
    </div>
</form>

<c:if test="${not empty erreur}">
    <div class="alert alert-error">${erreur}</div>
</c:if>

<!-- KPI -->
<div class="kpi-grid">
    <div class="kpi-card kpi-total">
        <div class="kpi-label">Total dépensé</div>
        <div class="kpi-value">
            <fmt:formatNumber value="${total}" type="number" maxFractionDigits="0"/>
            ${sessionScope.utilisateur.devise}
        </div>
    </div>
    <div class="kpi-card">
        <div class="kpi-label">Catégories actives</div>
        <div class="kpi-value">${parCat.size()}</div>
    </div>
</div>

<!-- Graphiques -->
<div class="charts-grid">
    <!-- Répartition par catégorie -->
    <div class="chart-card">
        <h3>Répartition par catégorie</h3>
        <canvas id="chartCategorie" width="350" height="350"></canvas>
        <table class="table-sm">
            <c:forEach var="entry" items="${parCat}">
                <tr>
                    <td>${entry.key}</td>
                    <td class="text-right">
                        <fmt:formatNumber value="${entry.value}" maxFractionDigits="0"/>
                        ${sessionScope.utilisateur.devise}
                    </td>
                </tr>
            </c:forEach>
        </table>
    </div>

    <!-- Évolution mensuelle -->
    <div class="chart-card">
        <h3>Évolution mensuelle</h3>
        <canvas id="chartEvolution" width="500" height="300"></canvas>
    </div>
</div>

<!-- Données JSON pour Chart.js -->
<script>
const dataCat = {
    labels: [<c:forEach var="e" items="${parCat}" varStatus="s">"${e.key}"${!s.last ? ',' : ''}</c:forEach>],
    values: [<c:forEach var="e" items="${parCat}" varStatus="s">${e.value}${!s.last ? ',' : ''}</c:forEach>]
};
const dataEvo = {
    labels: [<c:forEach var="e" items="${evolution}" varStatus="s">"${e.key}"${!s.last ? ',' : ''}</c:forEach>],
    values: [<c:forEach var="e" items="${evolution}" varStatus="s">${e.value}${!s.last ? ',' : ''}</c:forEach>]
};
</script>
<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.0/dist/chart.umd.min.js"></script>
<script src="${pageContext.request.contextPath}/js/charts.js"></script>

<jsp:include page="footer.jsp"/>
