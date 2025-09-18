package it.polimi.tiw.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import javax.servlet.ServletContext;
import javax.servlet.UnavailableException;

/**
 * Class to handle database connection.
 * 
 * @author Alessandro Bellotta
 *
 */
public abstract class ConnectionInitializer {
	/**
	 * Getter to retrieve connection parameters of the database from the context parameters.
	 * 
	 * @param context Servlet's context.
	 * @return Connection object.
	 * @throws UnavailableException
	 */
	public static Connection getConnection(ServletContext context) throws UnavailableException {
        try {
            String dbDriver = context.getInitParameter("dbDriver");
            String dbUrl = context.getInitParameter("dbUrl");
            String dbUser = context.getInitParameter("dbUser");
            String dbPassword = context.getInitParameter("dbPassword");
            Class.forName(dbDriver);
            return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
        } catch (ClassNotFoundException e) {
            throw new UnavailableException("Can't load database driver");
        } catch (SQLException e) {
            throw new UnavailableException("Can't connect to database");
        }
    }
}
