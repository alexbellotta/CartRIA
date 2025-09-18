package it.polimi.tiw.controller;
import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.UnavailableException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import it.polimi.tiw.beans.CartSeller;
import it.polimi.tiw.beans.Seller;
import it.polimi.tiw.beans.Order;
import it.polimi.tiw.beans.SellerProduct;
import it.polimi.tiw.beans.CartProduct;
import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.SellerDAO;
import it.polimi.tiw.dao.OrderDAO;
import it.polimi.tiw.dao.ProductDAO;
import it.polimi.tiw.utils.ConnectionInitializer;

/**
 * Servlet called in Orders->Show()->makeCall(GET)
 * Cart->sendOrder()->postJsonData(POST)
 * 
 * @author Alessandro Bellotta
 *
 */
@WebServlet("/orders")
@MultipartConfig
public class Orders extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private Connection connection;

    public void init() throws UnavailableException {
        this.connection = ConnectionInitializer.getConnection(getServletContext());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	List<Order> orders;
        OrderDAO orderDAO = new OrderDAO(connection);
        User user = (User)request.getSession().getAttribute("user");
        try {
        	orders = orderDAO.getOrders(user.getEmail());
        } catch (SQLException e) {
        	e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }
        Gson gson = new GsonBuilder().setDateFormat("dd/MM/yyyy").create();
        String json = gson.toJson(orders);
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(json);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
    	CartSeller cartSeller;
        request.setCharacterEncoding("UTF-8");
    	BufferedReader reader = request.getReader();
        StringBuilder stringBuilder = new StringBuilder();
        String line;
        while( ( line = reader.readLine() ) != null ) {
        	stringBuilder.append(line);
        }
        String body = stringBuilder.toString();
        Gson gson = new Gson();
        try {
        	cartSeller = gson.fromJson(body, CartSeller.class);
        } catch (JsonSyntaxException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        if( cartSeller.getSellerId() <= 0 ){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        if( cartSeller.getProductsList().stream().map(o -> o.getQuantity()).reduce(0, Integer::sum) == 0 ){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        ProductDAO productDAO = new ProductDAO(connection);
        SellerDAO sellerDAO = new SellerDAO(connection);    
        OrderDAO orderDAO = new OrderDAO(connection);
        for( CartProduct prod : cartSeller.getProductsList() ){
            try {
                if( ( prod == null ) || !productDAO.isSoldFromSeller(prod.getProductId(), cartSeller.getSellerId()) ){
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    return;
                }
            } catch(SQLException e) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                return;
            }
        }
        Seller seller;
        try {
			seller = sellerDAO.getSeller(cartSeller.getSellerId());
        } catch (SQLException ex) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }
        if( seller == null ){
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }
        double total = 0;
        for( CartProduct prod : cartSeller.getProductsList() ){
        	try {
        		total += productDAO.getDiscountedPrice(prod.getProductId(), cartSeller.getSellerId())*prod.getQuantity();
        	} catch (SQLException e) {
        		response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Errore nel calcolo del total.");
                return;
        	}
        }
        double shipmentCosts = 0;
        if( ( seller.getFreeShipping() == null ) ||  ( total < seller.getFreeShipping() ) ){
        	int quantity = 0;
        	for( CartProduct prod : cartSeller.getProductsList() )
        		quantity += prod.getQuantity();
            try{
                shipmentCosts = sellerDAO.getShipmentCosts(cartSeller.getSellerId(), quantity);
            } catch (SQLException e) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                return;
            }
        }
        User user = (User)request.getSession(false).getAttribute("user");
        Map<SellerProduct,Integer> map = new HashMap<>();
        for( CartProduct prod : cartSeller.getProductsList() ){
        	try {
				map.put(new SellerProduct(prod.getProductId(), seller.getId(), productDAO.getDiscountedPrice(prod.getProductId(), seller.getId()), productDAO.getDiscount(prod.getProductId(), seller.getId())), prod.getQuantity());
			} catch (SQLException e) {
				response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                return;
			}
        }
        try{
            orderDAO.createOrder(user, seller.getName(), shipmentCosts, total, map);
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }
        response.setStatus(HttpServletResponse.SC_OK);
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
