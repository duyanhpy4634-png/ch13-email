package murach.email;

import java.io.IOException;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import murach.business.User;
import murach.data.DBUtil;

public class SqlGatewayServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {
        request.setAttribute("sqlStatement", "SELECT u FROM User u");
        request.setAttribute("sqlResult", "");
        getServletContext()
                .getRequestDispatcher("/sqlGateway.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
                          throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String sqlStatement = request.getParameter("sqlStatement");
        if (sqlStatement == null) {
            sqlStatement = "";
        }
        sqlStatement = sqlStatement.trim();
        String sqlResult = "";

        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            if (sqlStatement.toLowerCase().startsWith("select")) {
                Query q = em.createQuery(sqlStatement);
                List<?> rows = q.getResultList();
                sqlResult = buildTable(rows);
            } else if (!sqlStatement.isEmpty()) {
                EntityTransaction trans = em.getTransaction();
                trans.begin();
                try {
                    int count = em.createQuery(sqlStatement).executeUpdate();
                    trans.commit();
                    sqlResult = "<p>The statement executed successfully.<br>"
                            + count + " row(s) affected.</p>";
                } catch (Exception e) {
                    if (trans.isActive()) {
                        trans.rollback();
                    }
                    throw e;
                }
            }
        } catch (Exception e) {
            Throwable t = (e.getCause() != null) ? e.getCause() : e;
            sqlResult = "<p>JPQL error: " + escape(t.toString()) + "</p>";
        } finally {
            em.close();
        }

        request.setAttribute("sqlStatement", escape(sqlStatement));
        request.setAttribute("sqlResult", sqlResult);
        getServletContext()
                .getRequestDispatcher("/sqlGateway.jsp")
                .forward(request, response);
    }

    private String buildTable(List<?> rows) {
        if (rows.isEmpty()) {
            return "<p>The statement returned no rows.</p>";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("<table border=\"1\" cellpadding=\"4\">");
        if (rows.get(0) instanceof User) {
            sb.append("<tr><th>ID</th><th>Email</th>"
                    + "<th>First Name</th><th>Last Name</th></tr>");
        }
        for (Object row : rows) {
            sb.append("<tr>");
            if (row instanceof User) {
                User u = (User) row;
                cell(sb, u.getUserId());
                cell(sb, u.getEmail());
                cell(sb, u.getFirstName());
                cell(sb, u.getLastName());
            } else if (row instanceof Object[]) {
                for (Object col : (Object[]) row) {
                    cell(sb, col);
                }
            } else {
                cell(sb, row);
            }
            sb.append("</tr>");
        }
        sb.append("</table>");
        return sb.toString();
    }

    private void cell(StringBuilder sb, Object value) {
        sb.append("<td>").append(escape(String.valueOf(value))).append("</td>");
    }

    private String escape(String s) {
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
