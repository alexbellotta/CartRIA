package it.polimi.tiw.controller;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.Serial;

/**
 * Servlet called in the home-page.js
 * Logout()->makeCall(POST)
 * 
 * @author Alessandro Bellotta
 *
 */
@WebServlet("/logout")
public class Logout extends HttpServlet {
    @Serial
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
    	response.setCharacterEncoding("UTF-8");
    	request.getSession(false).invalidate();
    	response.setStatus(HttpServletResponse.SC_OK);
    }

}
