package it.polimi.tiw.controller;
import com.google.gson.Gson;
import it.polimi.tiw.beans.User;
import it.polimi.tiw.beans.Group;
import it.polimi.tiw.beans.Seller;
import it.polimi.tiw.beans.Product;
import it.polimi.tiw.dao.SellerDAO;
import it.polimi.tiw.dao.ProductDAO;
import it.polimi.tiw.utils.ConnectionInitializer;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Search->showResults()->makeCall(GET)
 * 
 * @author Alessandro Bellotta
 *
 */
@WebServlet("/view")
@MultipartConfig
public class View extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private Connection connection;

    public void init() throws UnavailableException {
        this.connection = ConnectionInitializer.getConnection(getServletContext());
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	Group<Product,List<Group<Seller,Group<Double,Double>>>> info;
        request.setCharacterEncoding("UTF-8");
        String stringProductId = request.getParameter("productId");
        if( stringProductId == null || stringProductId.isEmpty() ){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        int productId;
        try{
            productId = Integer.parseInt(stringProductId);
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        if( productId < 0 ){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        ProductDAO productDAO = new ProductDAO(connection);
        SellerDAO sellerDAO = new SellerDAO(connection);
        List<Group<Seller,Group<Double,Double>>> tempCouple;
        Map<Seller,Group<Double,Double>> tempMap;
        try {
            productDAO.setProductViewed(((User)request.getSession(false).getAttribute("user")).getEmail(),productId);
            tempMap = sellerDAO.getSellersPriceAndDiscount(productId);
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }
        tempCouple = new ArrayList<Group<Seller,Group<Double,Double>>>();
        for( Seller seller : tempMap.keySet() )
        	tempCouple.add(new Group<Seller, Group<Double,Double>>(seller, tempMap.get(seller)));
        try {
        	info = new Group<Product,List<Group<Seller,Group<Double,Double>>>>(productDAO.getProduct(productId), tempCouple);
        } catch (SQLException e) {
        	response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }
        if( ( info == null ) || ( info.firstItem() == null ) || ( info.secondItem() == null ) ){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        Gson gson = new Gson();
        String json = gson.toJson(info);
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(json);
    }
    
    @Override
    public void destroy() {
        try {
            if( connection != null )
                connection.close();
        } catch (SQLException e) {
        	e.printStackTrace();
        }
    }
}
