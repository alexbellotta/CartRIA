package it.polimi.tiw.controller;
import javax.servlet.ServletException;
import javax.servlet.UnavailableException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import it.polimi.tiw.beans.Seller;
import it.polimi.tiw.beans.InfoCartSeller;
import it.polimi.tiw.beans.InfoCartProduct;
import it.polimi.tiw.beans.CartProduct;
import it.polimi.tiw.beans.CartSeller;
import it.polimi.tiw.dao.SellerDAO;
import it.polimi.tiw.dao.ProductDAO;
import it.polimi.tiw.utils.ConnectionInitializer;

import java.io.BufferedReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Servlet called in:
 * <br>
 * Cart->Show()->postJsonData(POST)
 * <br>
 * Search->openmodal()->postJsonData(POST)
 * 
 * @author Alessandro Bellotta
 *
 */
@WebServlet("/cartinfo")
@MultipartConfig
public class CartInfo extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private Connection connection;

    public void init() throws UnavailableException {
        this.connection = ConnectionInitializer.getConnection(getServletContext());
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	List<CartSeller> cart;
        request.setCharacterEncoding("UTF-8");
        BufferedReader reader = request.getReader();
        StringBuilder stringBuilder = new StringBuilder();
        String line;
        while( (line = reader.readLine()) != null ) {
            stringBuilder.append(line);
        }
        String requestBody = stringBuilder.toString();
        Gson gson = new Gson();
        Type typeToken = new TypeToken<List<CartSeller>>(){}.getType();
        try {
            cart = gson.fromJson(requestBody, typeToken);
        } catch (JsonSyntaxException e) {
        	response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        SellerDAO sellerDAO = new SellerDAO(connection);
        ProductDAO productDAO = new ProductDAO(connection);
        ArrayList<InfoCartSeller> info = new ArrayList<InfoCartSeller>();
        try {
            for( CartSeller cartSeller : cart ){
                if( cartSeller.getProductsList().size() == 0 ){
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    return;
                }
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
                Seller seller = sellerDAO.getSeller(cartSeller.getSellerId());
                if( seller == null ){
                    response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    return;
                }
                ArrayList<InfoCartProduct> products = new ArrayList<InfoCartProduct>();
                for( CartProduct product : cartSeller.getProductsList() ){
                    Double price = productDAO.getDiscountedPrice(product.getProductId(), seller.getId());
                    String photo = productDAO.getImagePath(product.getProductId());
                    InfoCartProduct prod = new InfoCartProduct(product.getProductId(), productDAO.getProduct(product.getProductId()).getName(), price, product.getQuantity(), photo);
                    products.add(prod);
                }
                InfoCartSeller infoCartSeller = new InfoCartSeller(seller.getId(), seller.getName(), products);
                info.add(infoCartSeller);
            }
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }
        String json = gson.toJson(info);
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
