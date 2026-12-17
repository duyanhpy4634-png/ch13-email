<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8">
    <title>Murach's Java Servlets and JSP</title>
    <link rel="stylesheet" href="styles/main.css" type="text/css"/>
</head>
<body>
    <h1>The Database Gateway</h1>
    <p>Enter a JPQL statement and click the Execute button.</p>

    <p>JPQL statement:</p>
    <form action="sqlGateway" method="post">
        <textarea name="sqlStatement" cols="60" rows="8">${sqlStatement}</textarea>
        <br>
        <input type="submit" value="Execute">
    </form>

    ${sqlResult}

    <p><a href="index.jsp">Return to email list</a></p>
</body>
</html>
