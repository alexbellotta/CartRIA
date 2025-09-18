package it.polimi.tiw.controller;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.UnavailableException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.google.gson.Gson;
import it.polimi.tiw.beans.Group;
import it.polimi.tiw.beans.SellerProduct;
import it.polimi.tiw.dao.ProductDAO;
import it.polimi.tiw.utils.ConnectionInitializer;

/**
 * Search->updateResults()->makeCall(GET)
 * 
 * @author Alessandro Bellotta
 *
 */
@WebServlet("/pricelist")
public class PriceList extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private Connection connection;

    public void init() throws UnavailableException {
        this.connection = ConnectionInitializer.getConnection(getServletContext());
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        ProductDAO productDAO = new ProductDAO(connection);
        List<SellerProduct> priceList;
        try{
            priceList = productDAO.getPriceList();
        } catch (SQLException e ) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }
        Gson gson = new Gson();
        String json = gson.toJson(priceList);
        response.setCharacterEncoding("UTF-8");
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");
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
