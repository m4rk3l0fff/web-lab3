package controller;


import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.inject.Inject;
import model.ResultsBean;
import jakarta.servlet.ServletException;
import java.io.IOException;


@WebServlet("/controller")
public class ControllerServlet extends HttpServlet {
    @Inject
    private ResultsBean resultsBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        String action = request.getParameter("action");

        if ("clear-history".equals(action)) {
            getServletContext().getNamedDispatcher("AreaCheckServlet")
                .forward(request, response);
            return;
        }
        
        String x = request.getParameter("x");
        String y = request.getParameter("y");
        String[] rs = request.getParameterValues("r");

        if (x == null && y == null && rs == null) {
            request.setAttribute("history", resultsBean.getResults());

            request.getRequestDispatcher("/WEB-INF/index.jsp")
                .forward(request, response);
            return;
        }
        if (x != null && y != null && rs != null && rs.length > 0) {
            getServletContext().getNamedDispatcher("AreaCheckServlet")
                .forward(request, response);
            return;
        }

        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        response.setContentType("text/plain;charset=UTF-8");
        response.getWriter().write("Необходимо указать X, Y и R");
    }
}
