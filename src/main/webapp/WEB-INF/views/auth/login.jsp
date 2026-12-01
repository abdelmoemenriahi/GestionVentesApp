<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Connexion</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <h1>Connexion</h1>

    <p style="color:red">${erreur}</p>

    <form method="post" action="${pageContext.request.contextPath}/login">
        <label>Email</label><br>
        <input type="email" name="email" required><br><br>
        <label>Mot de passe</label><br>
        <input type="password" name="password" required><br><br>
        <button type="submit">Se connecter</button>
    </form>
</body>
</html>