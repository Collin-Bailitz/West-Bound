<%--
  Created by IntelliJ IDEA.
  User: simon
  Date: 12/7/2026
  Time: 6:12 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>WestBound Login</title>
</head>
<body>
<h1>WestBound Login</h1>
<% if ("true".equals(request.getParameter("error"))) { %>
<p style="color: red;">Invalid username or password.</p>
<% } %>
<form action="login" method="post">
    <label>Username:</label>
    <input type="text" name="username" required>

    <label>Password:</label>
    <input type="password" name="password" required>

    <label>
        <input type="checkbox" name="rememberMe">
        Remember me
    </label>

    <button type="submit">Log In</button>
</form>
</body>
</html>
