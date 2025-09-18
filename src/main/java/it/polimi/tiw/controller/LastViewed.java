package it.polimi.tiw.controller;
import com.google.gson.Gson;
import it.polimi.tiw.beans.Product;
import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.ProductDAO;
import it.polimi.tiw.utils.ConnectionInitializer;
import javax.servlet.ServletException;
import javax.servlet.UnavailableException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Servlet called in Home -> Show() -> makeCall()
 * 
 * @author Alessandro Bellotta
 *
 */
@WebServlet("/lastviewed")
public class LastViewed extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private Connection connection;

    public void init() throws UnavailableException {
        this.connection = ConnectionInitializer.getConnection(getServletContext());
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        List<Product> products;
        ProductDAO productDAO = new ProductDAO(connection);
        try{
            products = productDAO.getFiveProducts(((User)request.getSession().getAttribute("user")).getEmail());
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }
        Gson gson = new Gson();
        String json = gson.toJson(products);
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(json);
    }

    @Override
    public void destroy() {
        try {
            if( connection != null ) {
                connection.close();
            }
        } catch (SQLException e) {
        	e.printStackTrace();
        }
    }

}
