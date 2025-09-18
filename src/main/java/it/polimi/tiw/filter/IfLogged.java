package it.polimi.tiw.filter;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import static javax.servlet.http.HttpServletResponse.SC_UNAUTHORIZED;

@WebFilter(urlPatterns = {"/LastViewed", "/cart", "/orders", "/PriceList", "/results", "/view", "/logout", "/CartInfo", "/immagine"})
public class IfLogged implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
    	HttpServletRequest requestHTTP = (HttpServletRequest) request;
        HttpSession session = requestHTTP.getSession();
        if( session.isNew() || ( session.getAttribute("user") == null ) ){
            ((HttpServletResponse)response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        chain.doFilter(request, response);
    }

}
