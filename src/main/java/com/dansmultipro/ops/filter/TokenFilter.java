package com.dansmultipro.ops.filter;

import com.dansmultipro.ops.pojo.AuthorizationPojo;
import com.dansmultipro.ops.util.JWTUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
public class TokenFilter extends OncePerRequestFilter {
    private final List<RequestMatcher> requestMatchers;

    public TokenFilter(List<RequestMatcher> requestMatchers) {
        this.requestMatchers = requestMatchers;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        var matched = requestMatchers.stream()
                .anyMatch(requestMatcher -> requestMatcher.matches(request));

        if (!matched){
            try {

                var authHeader = request.getHeader("Authorization");
                if (authHeader == null || !authHeader.startsWith("Bearer ")){
                    response.setStatus(HttpStatus.UNAUTHORIZED.value());
                    return;
                }

                var token = authHeader.substring(7);
                var claims = JWTUtil.validateToken(token);


                var data = new AuthorizationPojo(UUID.fromString(claims.get("id").toString()));
                var auth = new UsernamePasswordAuthenticationToken(data, null, List.of(new SimpleGrantedAuthority(claims.get("roleCode").toString())));

                SecurityContextHolder.getContext().setAuthentication(auth);
                filterChain.doFilter(request, response);
            } catch (Exception e){
                e.printStackTrace();
                response.setStatus(HttpStatus.UNAUTHORIZED.value());
            }
        } else {
            filterChain.doFilter(request, response);
        }
    }
}
