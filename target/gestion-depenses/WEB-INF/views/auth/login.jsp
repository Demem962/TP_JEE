<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Connexion – MesDépenses</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="auth-page">
<div class="auth-card">
    <h1>MesDépenses</h1>
    <h2>Connexion</h2>

    <c:if test="${param.inscrit eq '1'}">
        <div class="alert alert-success">Inscription réussie ! Vous pouvez vous connecter.</div>
    </c:if>
    <c:if test="${param.deconnecte eq '1'}">
        <div class="alert alert-info">Vous avez été déconnecté.</div>
    </c:if>
    <c:if test="${not empty erreur}">
        <div class="alert alert-error">${erreur}</div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/auth/login">
        <div class="form-group">
            <label for="email">Email</label>
            <input type="email" id="email" name="email" required autofocus>
        </div>
        <div class="form-group">
            <label for="motDePasse">Mot de passe</label>
            <input type="password" id="motDePasse" name="motDePasse" required>
        </div>
        <button type="submit" class="btn btn-primary btn-full">Se connecter</button>
    </form>
    <p class="auth-link">Pas encore de compte ?
        <a href="${pageContext.request.contextPath}/auth/register">S'inscrire</a>
    </p>
</div>
</body>
</html>
