
<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Connexion - GestionVentes</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>

<body class="login-page">

    <div class="login-container">

        <div class="login-card">

            <div class="login-logo">
                <span>GV</span>
            </div>

            <h1>Bienvenue</h1>

            <p class="login-subtitle">
                Connectez-vous à votre espace GestionVentes
            </p>

            <p class="login-error">${erreur}</p>

            <form method="post"
                  action="${pageContext.request.contextPath}/login"
                  class="login-form">

                <label for="email">Adresse email</label>
                <input type="email"
                       id="email"
                       name="email"
                       placeholder="exemple@email.com"
                       required>

                <label for="password">Mot de passe</label>
                <input type="password"
                       id="password"
                       name="password"
                       placeholder="Votre mot de passe"
                       required>

                <button type="submit" class="login-button">
                    Se connecter
                </button>

            </form>

            <div class="login-footer">
                GestionVentes &copy; 2026
            </div>

        </div>

    </div>

</body>
</html>
