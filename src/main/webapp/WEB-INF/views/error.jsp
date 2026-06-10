<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="fr">
<head><meta charset="UTF-8"><title>Erreur</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="auth-page">
<div class="auth-card" style="text-align:center">
    <h1>⚠️ Oops</h1>
    <p style="margin:1rem 0;color:#64748b">
        Une erreur est survenue (code ${pageContext.errorData.statusCode}).
    </p>
    <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary">Retour à l'accueil</a>
</div>
</body>
</html>
