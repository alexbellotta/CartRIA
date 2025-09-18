package it.polimi.tiw.dao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import it.polimi.tiw.beans.Group;
import it.polimi.tiw.beans.OrderDetail;
import it.polimi.tiw.beans.Order;
import it.polimi.tiw.beans.SellerProduct;
import it.polimi.tiw.beans.User;

/**
 * Class to implement the DAO (Data Object Access) structural pattern for the Order.
 * 
 * @author user Alessandro Bellotta
 *
 */
public class OrderDAO{
	private final Connection connessione;

    public OrderDAO(Connection connessione) {
        this.connessione = connessione;
    }
    
    /**
     * Retrieve the list of orders of the user. 
     * 
     * @param email User's email.
     * @return List of the orders, with the detail of each order, placed by the user.
     * @throws SQLException
     */
    public List<Order> getOrders(String email) throws SQLException {
    	List<Order> orders;
        String ordersQuery = "SELECT * FROM cart.order WHERE Email = ? ORDER BY ShipmentDate DESC";
        String orderDetailQuery = "SELECT * FROM cart.orderdetail WHERE OrderId = ?";
        PreparedStatement ordersStatement = connessione.prepareStatement(ordersQuery);
        ordersStatement.setString(1, email);
        ResultSet ordersResultSet = ordersStatement.executeQuery();
        PreparedStatement orderDetailStatement = connessione.prepareStatement(orderDetailQuery);
        orders = new ArrayList<>();
        while( ordersResultSet.next() ){
        	List<Group<OrderDetail, String>> dettagli;
        	orderDetailStatement.setInt(1, ordersResultSet.getInt("Id"));
            ResultSet orderDetailResultSet = orderDetailStatement.executeQuery();
            dettagli = new ArrayList<>();
            ProductDAO daoProdotto = new ProductDAO(connessione);
            while( orderDetailResultSet.next() )
            	dettagli.add(new Group<OrderDetail,String>(new OrderDetail(orderDetailResultSet.getInt("OrderId"), orderDetailResultSet.getInt("ProductId"), orderDetailResultSet.getDouble("ProductPrice"), orderDetailResultSet.getInt("Quantity")), daoProdotto.getProduct(orderDetailResultSet.getInt("ProductId")).getName()));
            Date data = ordersResultSet.getDate("ShipmentDate");
            if( ordersResultSet.wasNull() )
                data = null;
            orders.add(new Order(ordersResultSet.getInt("Id"), ordersResultSet.getDouble("Total"), ordersResultSet.getDouble("ShipmentCosts"), data, ordersResultSet.getString("ShipmentAddress"), ordersResultSet.getString("SellerName"), ordersResultSet.getString("Email"), dettagli));
        }
        return orders;
    }
    
    /**
     * Register on the database a new user's order. 
     * 
     * @param user User that placed the order.
     * @param sellerName Seller name for the products in the order.
     * @param shipmentCosts Shipment costs based on the seller's shipment policy.
     * @param total Total amount of money of the order.
     * @param quantity Number of items in the order. 
     * @throws SQLException
     */
    public void createOrder(User user, String sellerName, double shipmentCosts, double total, Map<SellerProduct,Integer> quantity) throws SQLException {
    	int orderId;
        connessione.setAutoCommit(false);
        String query = "INSERT INTO cart.order (Total, ShipmentCosts, ShipmentAddress, SellerName, Email) VALUES (?,?,?,?,?)";
        PreparedStatement statement1 = connessione.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
        try {
            statement1.setDouble(1, total);
            statement1.setDouble(2, shipmentCosts);
            statement1.setString(3, user.getAddress());
            statement1.setString(4, sellerName);
            statement1.setString(5, user.getEmail());
            if( statement1.executeUpdate() == 0 ) {
                throw new SQLException("Order creation failed.");
            }
            ResultSet chiavi = statement1.getGeneratedKeys();
            if( chiavi.next() ) {
            	orderId = chiavi.getInt(1);
            }else {
                throw new SQLException("Changes have been made but it's not possible.");
            }
            query = "INSERT INTO cart.orderdetail (OrderId, ProductId, ProductPrice, Quantity) VALUES (?,?,?,?);";
            PreparedStatement statement2 = connessione.prepareStatement(query);
            for( SellerProduct pdf : quantity.keySet() ){
                statement2.setInt(1, orderId);
                statement2.setInt(2, pdf.getProductId());
                statement2.setDouble(3, pdf.getDiscountedPrice());
                statement2.setInt(4, quantity.get(pdf));
                if ( statement2.executeUpdate() == 0 ) 
                    throw new SQLException("order detail creation failed.");
            }
            connessione.commit();
        } catch (SQLException e) {
            if( connessione != null )
            	connessione.rollback();
            throw e;
        } finally {
            connessione.setAutoCommit(true);
        }
    }
}