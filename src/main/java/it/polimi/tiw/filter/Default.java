package it.polimi.tiw.filter;
import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebFilter("/")
public class Default implements Filter {

    @Override
    public void init(FilterConfig config) throws ServletException {
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
    	HttpServletRequest requestHTTP = (HttpServletRequest) request;
        HttpSession session = requestHTTP.getSession();
        if( session.isNew() || ( session.getAttribute("user") == null ) ){
        	if( ( requestHTTP.getPathInfo() == null ) || ( requestHTTP.getPathInfo() == "" ) || ( requestHTTP.getPathInfo() == "/" ) ){
        		((HttpServletResponse) response).sendRedirect(requestHTTP.getContextPath() + "/login.html");
        		return;
        	}
        }
        if( ( requestHTTP.getPathInfo() != "/css/stylesheet.css" ) && ( requestHTTP.getPathInfo() != "/js/utils.js" ) && ( requestHTTP.getPathInfo() != "/js/login.js" ) && ( requestHTTP.getPathInfo() != "/js/home-page.js" ) && ( requestHTTP.getPathInfo() != "/home-page.html" ) && ( requestHTTP.getPathInfo() != "/login.html" )){
        	((HttpServletResponse) response).setStatus(HttpServletResponse.SC_NOT_FOUND);
        	return;
        }
        chain.doFilter(request, response);
    }

}
