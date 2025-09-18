package it.polimi.tiw.dao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import it.polimi.tiw.beans.Group;
import it.polimi.tiw.beans.ShipmentPolicy;
import it.polimi.tiw.beans.Seller;

/**
 * Class to implement the DAO (Data Object Access) structural pattern for the Seller.
 * 
 * @author user Alessandro Bellotta
 *
 */
public class SellerDAO {

    private final Connection connection;

    public SellerDAO(Connection connection) {
        this.connection = connection;
    }

    /**
     * Getter for the seller info based on his id.
     * 
     * @param sellerId The unique seller identifier.
     * @return Seller object with the info taken from the database.
     * @throws SQLException
     */
    public Seller getSeller(int sellerId) throws SQLException {
    	Double freeShipping;
    	String query = "SELECT * FROM cart.seller WHERE Id = ?";
        PreparedStatement statement = connection.prepareStatement(query);
        statement.setInt(1,sellerId);
        ResultSet resultSet = statement.executeQuery();
        if( !resultSet.next() ) return null;
        freeShipping = resultSet.getDouble("FreeShipping");
        if( resultSet.wasNull() )
        	freeShipping = null;
        return new Seller(resultSet.getInt("Id"), resultSet.getString("Name"), resultSet.getDouble("Rating"), freeShipping, this.getShipmentPolicies(resultSet.getInt("Id")));
    }

    /**
     * Getter for the shipment policies choosen by a seller.
     * 
     * @param sellerId The unique seller identifier.
     * @return A list of all the shipment policies of the seller.
     * @throws SQLException
     */
	public List<ShipmentPolicy> getShipmentPolicies(int sellerId) throws SQLException {
		List<ShipmentPolicy> shipmentPolicies;
		String query = "SELECT * FROM cart.shipmentpolicy WHERE SellerId = ?";
        PreparedStatement statement = connection.prepareStatement(query);
        statement.setInt(1, sellerId);
        ResultSet resultSet = statement.executeQuery();
        shipmentPolicies = new ArrayList<>();
        while( resultSet.next() ){
            Integer maxNumItems = resultSet.getInt("Max");
            if( resultSet.wasNull() )
                maxNumItems = null;
            shipmentPolicies.add(new ShipmentPolicy(resultSet.getInt("Id"), resultSet.getInt("SellerId"), resultSet.getInt("Min"), maxNumItems, resultSet.getDouble("Price")));
        }
        return shipmentPolicies;
	}
	
	/**
	 * Getter for retrieving seller info and price of a defined product.
	 * 
	 * @param productId The product unique identifier.
	 * @return A map containing Seller info and the price (already discounted) of the product.
	 * @throws SQLException
	 */
	public Map<Seller, Double> getSellerAndPrice(int productId) throws SQLException {
		Map<Seller, Double> sellers;
        String query = "SELECT F.*, Round((Price*(1-Discount)),2) AS Price FROM cart.sellerproduct PDF INNER JOIN cart.seller F ON PDF.SellerId = F.Id WHERE ProductId = ?";
        PreparedStatement statement = connection.prepareStatement(query);
        statement.setInt(1, productId);
        ResultSet resultSet = statement.executeQuery();
        sellers = new HashMap<>();
        while( resultSet.next() ){
            Double freeShipping = resultSet.getDouble("FreeShipping");
            if( resultSet.wasNull() )
            	freeShipping = null;
            sellers.put(new Seller(resultSet.getInt("Id"), resultSet.getString("Name"), resultSet.getDouble("Rating"), freeShipping, this.getShipmentPolicies(resultSet.getInt("Id"))), resultSet.getDouble("Price"));
        }
        return sellers;
    }
	
	/**
	 * Getter for retrieving the info about the shipment costs based on the number of items in the cart.
	 * Exception when numItems > Max on the database
	 * 
	 * @param sellerId The unique seller identifier.
	 * @param numItems Number of items the user has put in the cart.
	 * @return The total of the shipment costs, based on the shipment policy chooesn by the seller. 
	 * @throws SQLException
	 */
	public Integer getShipmentCosts(int sellerId, int numItems) throws SQLException {
        String query = "SELECT Price FROM cart.shipmentpolicy WHERE SellerId = ? AND Min <= ? AND (Max IS NULL OR Max >= ?)";
        PreparedStatement statement = connection.prepareStatement(query);
        statement.setInt(1, sellerId);
        statement.setInt(2, numItems);
        statement.setInt(3, numItems);
        ResultSet rs = statement.executeQuery();
        if( !rs.next() ) {
        	return null;
        }else {
        	return rs.getInt("Price");
        }
    }
	
	/**
	 * Getter for price and discount based on the seller.
	 * 
	 * @param productId The product unique identifier.
	 * @return Map with Seller info, price and discount of the product.
	 * @throws SQLException
	 */
	public Map<Seller, Group<Double,Double>> getSellersPriceAndDiscount(int productId) throws SQLException {
		Map<Seller, Group<Double,Double>> sellers;
        String query = "SELECT F.*, Round((Price*(1-Discount)),2) AS Price, Discount FROM cart.sellerproduct PDF INNER JOIN cart.seller F ON PDF.SellerId = F.Id WHERE ProductId = ?";
        PreparedStatement statement = connection.prepareStatement(query);
        statement.setInt(1, productId);
        ResultSet resultSet = statement.executeQuery();
        sellers = new HashMap<>();
        while( resultSet.next() ){
            Double freeShipping = resultSet.getDouble("FreeShipping");
            if( resultSet.wasNull() ) {
            	freeShipping = null;
            }
            Seller f = new Seller(resultSet.getInt("Id"), resultSet.getString("Name"), resultSet.getDouble("Rating"), freeShipping, this.getShipmentPolicies(resultSet.getInt("Id")));
            sellers.put(f, new Group<Double,Double>( resultSet.getDouble("Price"), resultSet.getDouble("Discount")));
        }
        return sellers;
    }
}
