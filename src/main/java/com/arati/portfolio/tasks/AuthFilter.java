package com.arati.portfolio.tasks;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
/** Protects /api/tasks/** with the Bearer token issued by /api/auth/login. */
@Component
public class AuthFilter extends OncePerRequestFilter {
    private final AuthService auth;
    public AuthFilter(AuthService auth) { this.auth = auth; }
    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        if (req.getRequestURI().startsWith("/api/tasks")) {
            String header = req.getHeader("Authorization");
            String email = (header != null && header.startsWith("Bearer ")) ? auth.verify(header.substring(7)) : null;
            if (email == null) {
                res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                res.setContentType("application/json");
                res.getWriter().write("{\"error\":\"Missing or invalid token\"}");
                return;
            }
            req.setAttribute("ownerEmail", email);
        }
        chain.doFilter(req, res);
    }
}
