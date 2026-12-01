<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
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
</body>
</html>
