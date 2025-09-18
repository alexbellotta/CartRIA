package it.polimi.tiw.controller;
import com.google.gson.Gson;
import it.polimi.tiw.utils.ConnectionInitializer;
import it.polimi.tiw.beans.Group;
import it.polimi.tiw.beans.Product;
import it.polimi.tiw.dao.ProductDAO;
import javax.servlet.ServletException;
import javax.servlet.UnavailableException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Search->search()->makeCall(GET)
 * 
 * @author Alessandro Bellotta
 *
 */
@WebServlet("/results")
@MultipartConfig
public class Results extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private Connection connection;

    public void init() throws UnavailableException {
        this.connection = ConnectionInitializer.getConnection(getServletContext());
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        List<Group<Product,Double>> products;
        request.setCharacterEncoding("UTF-8");
        String queryString = request.getParameter("queryString");
        if( ( queryString == null ) || queryString.isEmpty() ) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        ProductDAO productDAO = new ProductDAO(connection);
        try {
        	products = productDAO.getProducts(queryString);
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
