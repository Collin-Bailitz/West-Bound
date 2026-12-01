<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Something went wrong - West Bound</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="page">
    <header class="site-header"><span>West Bound</span></header>
    <main class="card error-card">
        <h1>Something went wrong</h1>
        <p class="intro"><c:out value="${errorMessage}"/></p>
        <p class="intro"><a href="${pageContext.request.contextPath}/index.jsp">Back to the start</a></p>
    </main>
</div>
</body>
</html>
