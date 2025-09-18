package it.polimi.tiw.filter;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter(urlPatterns = {"/login"})
public class IfNotLogged implements Filter {

        @Override
        public void init(FilterConfig filterConfig) {

        }

        @Override
        public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        	HttpServletRequest richiestaHTTP = (HttpServletRequest) request;
            HttpSession session = richiestaHTTP.getSession();
            if ( !session.isNew() && ( session.getAttribute("user") != null ) ){
                ((HttpServletResponse)response).sendRedirect(richiestaHTTP.getContextPath() +"/login.html");
                return;
            }
            chain.doFilter(request, response);
        }

}
