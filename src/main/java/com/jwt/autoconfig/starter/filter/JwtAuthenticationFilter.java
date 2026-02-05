package com.jwt.autoconfig.starter.filter;

import com.jwt.autoconfig.starter.properties.JwtAuthProperties;
import com.jwt.autoconfig.starter.util.JwtTokenUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

/**
 * JWT Authentication Filter
 * Filters incoming HTTP requests to validate JWT tokens in the Authorization header
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenUtil jwtTokenUtil;
    private final JwtAuthProperties jwtAuthProperties;

    public JwtAuthenticationFilter(JwtTokenUtil jwtTokenUtil, JwtAuthProperties jwtAuthProperties) {
        this.jwtTokenUtil = jwtTokenUtil;
        this.jwtAuthProperties = jwtAuthProperties;
    }

    /**
     * Filter JWT tokens from incoming requests
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String jwt = getTokenFromRequest(request);

            if (StringUtils.hasText(jwt) && jwtTokenUtil.validateToken(jwt)) {
                String username = jwtTokenUtil.getUsernameFromToken(jwt);

                UsernamePasswordAuthenticationToken authentication = 
                    new UsernamePasswordAuthenticationToken(username, null, new ArrayList<>());
                
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception ex) {
            logger.error("Could not set user authentication in security context", ex);
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extract JWT token from Authorization header
     * Expected format: Bearer <token>
     * 
     * @param request HTTP request
     * @return JWT token or null if not found
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(jwtAuthProperties.getHeaderString());
        
        if (StringUtils.hasText(bearerToken) 
            && bearerToken.startsWith(jwtAuthProperties.getTokenPrefix())) {
            return bearerToken.substring(jwtAuthProperties.getTokenPrefix().length()).trim();
        }
        
        return null;
    }
}
