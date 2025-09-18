package it.polimi.tiw.dao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import it.polimi.tiw.beans.Group;
import it.polimi.tiw.beans.Product;
import it.polimi.tiw.beans.SellerProduct;

/**
 * Class to implement the DAO (Data Object Access) structural pattern for the Product.
 * 
 * @author user Alessandro Bellotta
 *
 */
public class ProductDAO{
	
	private final Connection connessione;

    public ProductDAO(Connection connessione) {
        this.connessione = connessione;
    }
    
    /**
     * Getter to retrieve info of a given product.
     * 
     * @param productId Product unique identifier.
     * @return Product object with all the info retrieved from the database.
     * @throws SQLException
     */
    public Product getProduct(int productId) throws SQLException {
    	String query = "SELECT * FROM cart.product WHERE Id = ?";
        PreparedStatement statement = connessione.prepareStatement(query);
        statement.setInt(1, productId);
        ResultSet resultSet = statement.executeQuery();
        if( resultSet.next() )
            return new Product(resultSet.getInt("Id"), resultSet.getString("Name"), resultSet.getString("Description"), resultSet.getString("Photo"), resultSet.getString("Category"));
        return null;
    }
    
    /**
     * Retrieve info about a product sold by the defined seller.
     * 
     * @param productId Product unique identifier.
     * @param sellerId Seller unique identifier.
     * @return Seller's product info from the database
     * @throws SQLException
     */
    public SellerProduct getSellerProduct(int productId, int sellerId) throws SQLException {
    	String query = "SELECT * FROM cart.sellerproduct WHERE ProductId = ? AND SellerId = ?";
        PreparedStatement statement = connessione.prepareStatement(query);
        statement.setInt(1, productId);
        statement.setInt(2, sellerId);
        ResultSet resultSet = statement.executeQuery();
        if( resultSet.next() )
            return new SellerProduct(resultSet.getInt("ProductId"), resultSet.getInt("SellerId"), resultSet.getDouble("Price"), resultSet.getDouble("Discount") );
        return null;
    }
    
    /**
     * Retrieve the last five products seen by the user, or some recommended products.
     * 
     * @param email User's email.
     * @return A list of 5 products.
     * @throws SQLException
     */
    public List<Product> getFiveProducts(String email) throws SQLException {
    	List<Product> lastSeen;
        String query = "SELECT P.*, Timestamp FROM cart.view v1 INNER JOIN cart.product P ON P.Id = v1.ProductId WHERE Timestamp = (SELECT MAX(Timestamp) FROM cart.view v2 WHERE P.Id IN (SELECT ProductId FROM cart.sellerproduct) AND v2.Email = ? AND v2.ProductId = v1.ProductId) ORDER BY Timestamp DESC LIMIT 5";
        PreparedStatement statement = connessione.prepareStatement(query);
        statement.setString(1, email);
        ResultSet resultSet = statement.executeQuery();
        lastSeen = new ArrayList<>();
        while ( resultSet.next() )
        	lastSeen.add(new Product(resultSet.getInt("Id"), resultSet.getString("Name"), resultSet.getString("Description"), resultSet.getString("Photo"), resultSet.getString("Category")));
        if( lastSeen.size() < 5 ) {
            Queue<Product> fiveDefault = getFiveDefaultProducts(lastSeen);
	        while( !fiveDefault.isEmpty() && ( lastSeen.size() < 5 ) ){
	            if( !lastSeen.contains(fiveDefault.peek()) )
	            	lastSeen.add(fiveDefault.poll());
	        }
        }
	    return lastSeen;
    }
    
    /**
     * Retrieve some products based on the default category, in case the user hasn't already seen 5 products.
     * 
     * @param toAvoid List of the product already seen by the user.
     * @return Queue containing some Products.
     * @throws SQLException
     */
    private Queue<Product> getFiveDefaultProducts(List<Product> toAvoid) throws SQLException {
    	Queue<Product> lasts;
        String query = "SELECT * FROM cart.product P WHERE P.Category = 'Electronics' AND P.Id IN (SELECT ProductId FROM cart.sellerproduct WHERE Discount > 0.00)";
        if( !toAvoid.isEmpty() ){
            query += " AND P.Id NOT IN (";
                for( int i=0; i<toAvoid.size(); i++ ){
                    query += " ? ";
                    if( i != toAvoid.size()-1 )
                    	query += ", ";
                }
            query += " ) ";
        }
        query += " ORDER BY RAND() LIMIT 5";
        lasts = new LinkedList<>();
        PreparedStatement statement = connessione.prepareStatement(query);
        for( int i=0; i<toAvoid.size(); i++ )
            statement.setInt(i+1, toAvoid.get(i).getId());
        ResultSet resultSet = statement.executeQuery();
        while( resultSet.next() )
        	lasts.add( new Product(resultSet.getInt("Id"), resultSet.getString("Name"), resultSet.getString("Description"), resultSet.getString("Photo"), resultSet.getString("Category")) );
        return lasts;
    }
	
    /**
     * Calculates the discounted price of a product.
     * 
     * @param productId Product unique identifier.
     * @param sellerId Seller unique identifier.
     * @return Discounte price of a specific product sold by a specific seller.
     * @throws SQLException
     */
    public double getDiscountedPrice(int productId, int sellerId) throws SQLException {
        String query = "SELECT ProductId, SellerId, Round((Price*(1-Discount)),2) AS Price FROM cart.sellerproduct WHERE ProductId = ? AND SellerId = ?";
        PreparedStatement statement = connessione.prepareStatement(query);
        statement.setInt(1, productId);
        statement.setInt(2, sellerId);
        ResultSet resultSet = statement.executeQuery();
        resultSet.next();
        return resultSet.getDouble("Price");
    }
     
    /**
     * Retrieve the discount of a product sold by a given seller.
     * 
     * @param productId Product unique identifier.
     * @param sellerId Seller unique identifier.
     * @return The discount a seller has placed on a certain product.
     * @throws SQLException
     */
    public double getDiscount(int productId, int sellerId) throws SQLException {
        String query = "SELECT Discount FROM cart.sellerproduct WHERE ProductId = ? AND SellerId = ?";
        PreparedStatement statement = connessione.prepareStatement(query);
        statement.setInt(1, productId);
        statement.setInt(2, sellerId);
        ResultSet resultSet = statement.executeQuery();
        resultSet.next();
        return resultSet.getDouble("Discount");
    }
    
    /**
     * Check if a given product is sold by a given seller. 
     * 
     * @param productId Product unique identifier.
     * @param sellerId Seller unique identifier.
     * @return True if the product is sold by the seller, false otherwise.
     * @throws SQLException
     */
    public boolean isSoldFromSeller(int productId, int sellerId) throws SQLException {
        String query = "SELECT * FROM cart.sellerproduct WHERE ProductId = ? AND SellerId = ?";
        PreparedStatement statement = connessione.prepareStatement(query);
        statement.setInt(1, productId);
        statement.setInt(2, sellerId);
        ResultSet resultSet = statement.executeQuery();
        return resultSet.next();
    }
    
    /**
     * Retrieve the relative path of a product's image.
     * 
     * @param productId Product unique identifier.
     * @return Relative path of the image.
     * @throws SQLException
     */
    public String getImagePath(int productId) throws SQLException {
        String query = "SELECT Photo FROM cart.product P INNER JOIN cart.sellerproduct PDF ON P.Id = PDF.ProductId WHERE Id = ?";
        PreparedStatement statement = connessione.prepareStatement(query);
        statement.setInt(1, productId);
        ResultSet resultSet = statement.executeQuery();
        resultSet.next();
        return resultSet.getString("Photo");
    }
    
    /**
     * Retrieve products after user search a keyword in the search field.
     * 
     * @param queryString Keyword the user put in the search field.
     * @return List of products, organized by product info and best price.
     * @throws SQLException
     */
    public List<Group<Product,Double>> getProducts(String queryString) throws SQLException {
    	List<Group<Product, Double>> products;
    	String query = "SELECT P.*, Min(Round((Price*(1-Discount)),2)) AS Min FROM cart.product P INNER JOIN cart.sellerproduct PDF ON P.Id = PDF.ProductId WHERE P.Name LIKE ? OR P.Description LIKE ? GROUP BY P.Id ORDER BY Min;";
        PreparedStatement statement = connessione.prepareStatement(query);
        statement.setString(1, "%" + queryString + "%");
        statement.setString(2, "%" + queryString + "%");
        ResultSet resultSet = statement.executeQuery();
        products = new LinkedList<>();
        while( resultSet.next() )
        	products.add(new Group<Product,Double>(new Product(resultSet.getInt("Id"), resultSet.getString("Name"), resultSet.getString("Description"), resultSet.getString("Photo"), resultSet.getString("Category")), resultSet.getDouble("Min")));
        return products;
    }
    
    /**
     * Register in the database the product seen by the user.
     * A produc is "seen" when the user open its details in the "results" page.
     * 
     * @param user User that has seen the product.
     * @param productId Product unique identifier.
     * @throws SQLException
     */
    public void setProductViewed(String email, int productId) throws SQLException {
        String query = "INSERT INTO cart.view (Email, ProductId) VALUES(?, ?)";
        PreparedStatement statement = connessione.prepareStatement(query);
        statement.setString(1, email);
        statement.setInt(2, productId);
        statement.executeUpdate();
    }
    
    /**
     * Retieve a list of SellerProduct
     * 
     * @see SellerProduct
     * @return SellerProduct object with seller id and product id from the database.
     * @throws SQLException
     */
    public List<SellerProduct> getPriceList() throws SQLException {
    	List<SellerProduct> results = new ArrayList<>();
    	String query = "SELECT ProductId, SellerId FROM cart.sellerproduct";
        PreparedStatement statement = connessione.prepareStatement(query);
        ResultSet resultSet = statement.executeQuery();
        while( resultSet.next() )
        	results.add(getSellerProduct(resultSet.getInt("ProductId"), resultSet.getInt("SellerId")));
        return results;
    }
}