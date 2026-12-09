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
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <title>WestBound Login</title>
</head>
<body>
<h1 style="color:antiquewhite">WestBound Login</h1>
<% if ("true".equals(request.getParameter("error"))) { %>
<p style="color: red;">Invalid username or password.</p>
<% } %>
<form action="login" method="post">
    <label style="color:antiquewhite">Username:</label>
    <input type="text" style="font-family: Georgia, Palatino Linotype, Book Antiqua, serif" name="username" required>

    <label style="color:antiquewhite" style="font-family: Georgia, Palatino Linotype, Book Antiqua, serif">Password:</label>
    <input type="password" name="password" required>

    <label style="color:antiquewhite">
        <input type="checkbox" name="rememberMe">
        Remember me
    </label>

    <button type="submit" class="btn-primary">Log In</button>
</form>
</body>
</html>
