package it.polimi.tiw.dao;
import it.polimi.tiw.beans.User;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Connection;

/**
 * Class to implement the DAO (Data Object Access) structural pattern for the User.
 * 
 * @author user Alessandro Bellotta
 *
 */
public class UserDAO {

    private final Connection connection;

    public UserDAO(Connection connection) {
        this.connection = connection;
    }

    /**
     * Check if the user is already registered in the database.
     * 
     * @param email User's email.
     * @return True if already registered, false otherwise.
     * @throws SQLException
     */
    public boolean isAlreadyRegistered(String email) throws SQLException {
    	String query = "SELECT Email FROM cart.user WHERE BINARY Email = ?";
        PreparedStatement statement = connection.prepareStatement(query);
        statement.setString(1, email);
        ResultSet resultSet = statement.executeQuery();
        return resultSet.next();
    }

    /**
     * Retrieve user's info from the database.
     * 
     * @param email User's email.
     * @param password User's password.
     * @return User object with the info retrieved from the database.
     * @throws SQLException
     */
    public User getUser(String email, String password) throws SQLException {
    	String query = "SELECT * FROM cart.user WHERE BINARY Email = ? AND BINARY Password = ?";
        PreparedStatement statement = connection.prepareStatement(query);
        statement.setString(1, email);
        statement.setString(2, password);
        ResultSet resultSet = statement.executeQuery();
        if ( !resultSet.next() ) {
            return null;
        }
        return new User(resultSet.getString("Email"), resultSet.getString("Name"), resultSet.getString("Surname"), resultSet.getString("Address"));
    }

    /**
     * Check if the email is in a valid format.
     * 
     * @param email User's email.
     * @return true if the email is valid, false otherwise.
     */
    public static boolean isEmailValid(String email) {
        return ( email != null ) && ( email.matches("^(([^<>()\\[\\]\\\\.,;:\\s@\"]+(\\.[^<>()\\[\\]\\\\.,;:\\s@\"]+)*)|(\".+\"))@((\\[\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}])|(([a-zA-Z\\-\\d]+\\.)+[a-zA-Z]{2,}))$") ) && ( email.length() <= 50 );
    }
}
