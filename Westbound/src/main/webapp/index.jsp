<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    String username = (String) session.getAttribute("username");

    com.westbound.westbound.model.Player player = null;

    if (username != null) {
        com.westbound.westbound.service.PlayerService playerService =
                new com.westbound.westbound.service.PlayerService();

        player = playerService.getPlayer(username);
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>West Bound: A Trail of Choices</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

</head>
<body>
<div class="page">
    <% if (player != null) { %>

    <h2 style="color:antiquewhite">Welcome back, <%= player.getUsername() %>!</h2>

    <p style="color:antiquewhite">
        You've found
        <%= player.getEndingCount() %> of 2 endings.
    </p>

    <% } %>
    <header class="site-header"><span>A Trail of Choices</span></header>
    <main class="card">
        <h1>West Bound</h1>
        <p class="intro">Lead your family west. Read each scene, choose what to do, and see where the trail takes you.</p>
        <form method="post" action="${pageContext.request.contextPath}/game">
            <input type="hidden" name="action" value="start">
            <button type="submit" class="btn-primary">Begin Journey</button>
        </form>
    </main>
</div>
<form action="${pageContext.request.contextPath}/logout" method="post">
    <button type="submit" class="btn-primary">Log Out</button>
</form>
</body>

</html>
