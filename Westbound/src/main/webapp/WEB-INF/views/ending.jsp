<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${scene.title}"/> - West Bound</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="page">
    <header class="site-header"><span>West Bound</span></header>
    <main class="card">
        <p class="ending-label">The End</p>
        <h1><c:out value="${scene.title}"/></h1>
        <p class="narrative"><c:out value="${scene.description}"/></p>
        <p class="progress">Your journey is over after ${state.choiceCount} choices.</p>

        <form method="post" action="${pageContext.request.contextPath}/game">
            <input type="hidden" name="action" value="restart">
            <button type="submit" class="btn-primary">Start Another Journey</button>
        </form>
    </main>
</div>
<form action="${pageContext.request.contextPath}/logout" method="post">
    <button type="submit" class="btn-primary">Log Out</button>
</form>
</body>
</html>
