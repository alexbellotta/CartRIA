package it.polimi.tiw.controller;
import com.google.gson.Gson;
import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.UserDAO;
import it.polimi.tiw.utils.ConnectionInitializer;
import javax.servlet.UnavailableException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Servlet called in the login.js file.
 * makeCall(POST)
 * 
 * @author Alessandro Bellotta
 */
@WebServlet("/login")
@MultipartConfig
public class Login extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private Connection connection;

    public void init() throws UnavailableException {
        this.connection = ConnectionInitializer.getConnection(getServletContext());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String email, password;
        User user;
        request.setCharacterEncoding("UTF-8");
        email = request.getParameter("email");
        password = request.getParameter("password");
        if( ( email == null ) || ( email.isEmpty() ) || ( password == null ) || ( password.isEmpty() ) ){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        user = null;
        UserDAO userDAO = new UserDAO(connection);
        try {
            if( UserDAO.isEmailValid(email) && userDAO.isAlreadyRegistered(email) )
            	user = userDAO.getUser(email, password);
            else {
            	response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
        } catch (SQLException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Errore durante il controllo delle credenziali.");
            return;
        }
        if( user == null ){
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        request.getSession(true).setAttribute("user", user);
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().println(new Gson().toJson(user.getEmail()));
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
