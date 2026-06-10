<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${pageTitle != null ? pageTitle : 'Gestion des Dépenses'}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<nav class="navbar">
    <div class="nav-brand">MesDépenses</div>
    <div class="nav-links">
        <a href="${pageContext.request.contextPath}/dashboard">Tableau de bord</a>
        <a href="${pageContext.request.contextPath}/depenses">Dépenses</a>
        <a href="${pageContext.request.contextPath}/categories">Catégories</a>
        <a href="${pageContext.request.contextPath}/profil">
            ${sessionScope.utilisateur.nomAffichage}
        </a>
        <a href="${pageContext.request.contextPath}/auth/logout" class="btn-logout">Déconnexion</a>
    </div>
</nav>
<main class="container">
