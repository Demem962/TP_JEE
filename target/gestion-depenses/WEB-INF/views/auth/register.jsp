<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Inscription – MesDépenses</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="auth-page">
<div class="auth-card">
    <h1>MesDépenses</h1>
    <h2>Inscription</h2>

    <c:if test="${not empty erreur}">
        <div class="alert alert-error">${erreur}</div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/auth/register">
        <div class="form-group">
            <label>Nom d'affichage</label>
            <input type="text" name="nomAffichage" required>
        </div>
        <div class="form-group">
            <label>Email</label>
            <input type="email" name="email" required>
        </div>
        <div class="form-group">
            <label>Mot de passe (min. 6 caractères)</label>
            <input type="password" name="motDePasse" required minlength="6">
        </div>
        <div class="form-group">
            <label>Confirmer le mot de passe</label>
            <input type="password" name="motDePasseConfirm" required>
        </div>
        <button type="submit" class="btn btn-primary btn-full">Créer mon compte</button>
    </form>
    <p class="auth-link">Déjà un compte ?
        <a href="${pageContext.request.contextPath}/auth/login">Se connecter</a>
    </p>
</div>
</body>
</html>
