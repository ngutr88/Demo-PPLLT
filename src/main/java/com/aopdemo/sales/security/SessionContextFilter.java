package com.aopdemo.sales.security;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class SessionContextFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        try {
            if (request instanceof HttpServletRequest httpReq) {
                HttpSession session = httpReq.getSession(false);
                if (session != null) {
                    Object userObj = session.getAttribute(UserContext.SESSION_ATTR);
                    if (userObj instanceof UserSession userSession) {
                        UserContext.setCurrentUser(userSession);
                    }
                }
            }
            chain.doFilter(request, response);
        } finally {
            UserContext.clear();
        }
    }
}
