<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>


<!DOCTYPE html>
<html>
    <head>
        <title>Результат проверки</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <main>
            <section class="result-section">
                <h2>Результат проверки</h2>

                <table>
                    <tr>
                        <th>X</th>
                        <th>Y</th>
                        <th>R</th>
                        <th>Результат</th>
                    </tr>
                    <c:forEach var="result" items="${requestScope.results}">
                        <tr>
                            <td>${result.x}</td>
                            <td>${result.y}</td>
                            <td>${result.r}</td>
                            <td class="${result.hit ? 'hit' : 'miss'}">
                                ${result.hit ? 'Попадание' : 'Промах'}
                            </td>
                        </tr>
                    </c:forEach>
                </table>

                <a class="back-button" href="${pageContext.request.contextPath}/controller">
                    Вернуться к форме
                </a>
            </section>
        </main>
    </body>
</html>
