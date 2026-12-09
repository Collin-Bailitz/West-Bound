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
        <h1><c:out value="${scene.title}"/></h1>
        <p class="narrative"><c:out value="${scene.description}"/></p>

        <form class="choices" method="post" action="${pageContext.request.contextPath}/game">
            <input type="hidden" name="action" value="choose">
            <c:forEach var="choice" items="${scene.choices}">
                <button type="submit" class="choice-btn" name="choice" value="<c:out value='${choice.id}'/>">
                    <c:out value="${choice.text}"/>
                </button>
            </c:forEach>
        </form>

        <p class="progress">Choices made so far: ${state.choiceCount}</p>
    </main>
</div>
<form action="${pageContext.request.contextPath}/logout" method="post">
    <button type="submit" class="btn-primary">Log Out</button>
</form>
</body>
</html>
