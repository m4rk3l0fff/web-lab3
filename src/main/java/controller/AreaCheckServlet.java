package controller;


import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.ServletException;
import jakarta.inject.Inject;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;

import java.sql.SQLException;

import model.InputValidator;
import model.HitChecker;
import model.PointResult;
import model.ResultsBean;


public class AreaCheckServlet extends HttpServlet {
    @Inject
    private ResultsBean resultsBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        if ("clear-history".equals(request.getParameter("action"))) {
            try {
                resultsBean.clearResults();
                response.sendRedirect(
                    request.getContextPath() + "/controller"
                );

            } catch (SQLException e) {
                getServletContext().log("Ошибка очистки истории", e);

                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.setContentType("text/plain;charset=UTF-8");
                response.getWriter().write("Не удалось очистить историю");
            }

            return;
        }
        
        String x_ = request.getParameter("x");
        String y_ = request.getParameter("y");
        String[] rs_ = request.getParameterValues("r");

        if (x_ == null || y_ == null || rs_ == null || rs_.length == 0) {
            sendBadRequest(response, "Необходимо указать X, Y и R");
            return;
        }

        BigDecimal x;
        BigDecimal y;
        List<BigDecimal> rs = new ArrayList<>();

        try {
            x = new BigDecimal(x_.trim().replace(',', '.'));
            y = new BigDecimal(y_.trim().replace(',', '.'));

            for (String r : rs_) {
                rs.add(new BigDecimal(r.trim().replace(',', '.')));
            }
        } catch (NumberFormatException e) {
            sendBadRequest(response, "Координаты и радиусы должны быть числами");
            return;
        }

        String source = request.getParameter("source");

        if (!"form".equals(source) && !"graph".equals(source)) {
            sendBadRequest(response, "Неизвестный источник запроса");
            return;
        }

        boolean validY = "graph".equals(source)
            ? InputValidator.isValidGraphY(y)
            : InputValidator.isValidY(y);

        if (!InputValidator.isValidX(x)) {
            sendBadRequest(response, "X должен принадлежать интервалу (-3; 5)");
            return;
        }

        if (!validY) {
            sendBadRequest(response, "Недопустимое значение Y");
            return;
        }

        for (BigDecimal r : rs) {
            if (!InputValidator.isValidR(r)) {
                sendBadRequest(response, "Допустимые значения R: 1, 1.5, 2, 2.5, 3");
                return;
            }
        }

        List<PointResult> results = new ArrayList<>();

        for (BigDecimal r : rs) {
            boolean hit = HitChecker.checkHit(x, y, r);

            PointResult result = new PointResult(x, y, r, hit);

            results.add(result);
        }

        try {
            resultsBean.addResults(results);
        } catch (SQLException e) {
            getServletContext().log("Ошибка сохранения результатов", e);

            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.setContentType("text/plain;charset=UTF-8");
            response.getWriter().write("Не удалось сохранить результаты");
            return;
        }

        request.setAttribute("results", results);
        request.getRequestDispatcher("/WEB-INF/result.jsp")
            .forward(request, response);
    }

    private void sendBadRequest(HttpServletResponse response, String message)
        throws IOException {

        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        response.setContentType("text/plain;charset=UTF-8");
        response.getWriter().write(message);
    }
}
