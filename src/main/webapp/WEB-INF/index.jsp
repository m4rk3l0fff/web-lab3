<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>


<!DOCTYPE html>
<html>
    <head>
        <title>Web Lab 3</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
        <script src="${pageContext.request.contextPath}/js/main.js" defer></script>
    </head>
    <body>
        <header>
            <h1>Лабораторная работа №3</h1>
            <p>ФИО: Казначеев Данила Константинович</p>
            <p>Группа: P3209</p>
            <p>Вариант: 32096</p>
        </header>

        <main>
            <section>
                <canvas id="graph" width="500" height="500"></canvas>

                <div id="error-message"></div>

                <h2>Проверка попадания точки</h2>
                <form action="${pageContext.request.contextPath}/controller" method="GET" id="point-form" novalidate>
                    <p class="field-title">Координата X</p>
                    <input type="text" name="x" id="x" placeholder="Введите X от −3 до 5" required>

                    <p class="field-title">Координата Y</p>
                    <div class="y-buttons">
                        <button type="button" class="y-button" value="-5">-5</button>
                        <button type="button" class="y-button" value="-4">-4</button>
                        <button type="button" class="y-button" value="-3">-3</button>
                        <button type="button" class="y-button" value="-2">-2</button>
                        <button type="button" class="y-button" value="-1">-1</button>
                        <button type="button" class="y-button" value="0">0</button>
                        <button type="button" class="y-button" value="1">1</button>
                        <button type="button" class="y-button" value="2">2</button>
                        <button type="button" class="y-button" value="3">3</button>
                    </div>

                    <input type="hidden" name="y" id="y">

                    <p class="field-title">Радиус R</p>
                    <div class="r-checkboxes">
                        <label>
                            <input type="checkbox" class="r-checkbox" name="r" value="1">
                            1
                        </label>
                        <label>
                            <input type="checkbox" class="r-checkbox" name="r" value="1.5">
                            1.5
                        </label>
                        <label>
                            <input type="checkbox" class="r-checkbox" name="r" value="2">
                            2
                        </label>
                        <label>
                            <input type="checkbox" class="r-checkbox" name="r" value="2.5">
                            2.5
                        </label>
                        <label>
                            <input type="checkbox" class="r-checkbox" name="r" value="3">
                            3
                        </label>
                    </div>

                    <input type="hidden" name="source" value="form">

                    <button type="submit">Проверить</button>
                </form>

                <h2>История проверок</h2>

                <table id="history-table">
                    <tr>
                        <th>X</th>
                        <th>Y</th>
                        <th>R</th>
                        <th>Результат</th>
                    </tr>

                    <c:forEach var="point" items="${applicationScope.resultsBean.results}">
                        <tr>
                            <td>${point.x}</td>
                            <td>${point.y}</td>
                            <td>${point.r}</td>
                            <td class="${point.hit ? 'hit' : 'miss'}">${point.hit ? 'Попадание' : 'Промах'}</td>
                        </tr>
                    </c:forEach>
                </table>

                <form action="${requestScope.history}/controller" method="GET" class="history-actions">
                    <input type="hidden" name="action" value="clear-history">

                    <button type="submit" id="clear-history-button">
                        Очистить историю
                    </button>

                    <p>Все сохранённые результаты будут удалены.</p>
                </form>
            </section>
        </main>
    </body>
</html>
