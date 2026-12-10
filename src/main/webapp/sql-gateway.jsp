<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>SQL Gateway</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css" type="text/css"/>
</head>
<body>
    <h1>The SQL Gateway</h1>

    <p>Click Execute to see the total number of registered users.</p>

    <form class="sql-form" action="${pageContext.request.contextPath}/sqlGateway" method="post">
        <label for="sqlStatement">SQL statement:</label>
        <textarea id="sqlStatement" name="sqlStatement" rows="8" cols="60" maxlength="1000"><c:out value="${sql}" /></textarea>
        <input type="submit" value="Execute">
    </form>

    <p id="sql-result"><strong>SQL result:</strong></p>
    <c:choose>
        <c:when test="${not empty columns}">
            <div class="result-table">
                <table aria-labelledby="sql-result">
                    <thead>
                    <tr>
                        <c:forEach var="column" items="${columns}">
                            <th scope="col"><c:out value="${column}"/></th>
                        </c:forEach>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="row" items="${rows}">
                        <tr>
                            <c:forEach var="value" items="${row}">
                                <td><c:out value="${value}"/></td>
                            </c:forEach>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:when>
        <c:when test="${not empty message}">
            <p class="message" role="status"><c:out value="${message}"/></p>
        </c:when>
    </c:choose>

    <p class="page-link"><a href="${pageContext.request.contextPath}/emailList">Return to email list</a></p>
</body>
</html>
