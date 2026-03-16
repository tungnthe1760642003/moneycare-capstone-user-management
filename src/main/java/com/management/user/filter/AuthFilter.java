package com.management.user.filter;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.management.user.Utils.CommonConstants;
import com.management.user.Utils.CookieUtil;
import com.management.user.Utils.ResponseUtils;
import com.management.user.service.TokenService;
import com.management.user.tenant.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

import static com.management.user.Utils.CommonConstants.ACCESS_TOKEN;

@Slf4j
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class AuthFilter extends OncePerRequestFilter {

    @Autowired
    private TokenService tokenService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        // Các path public / không cần auth
        if (path.equals("/users/register")
                || path.startsWith("/auth")
                || path.startsWith("/internal/users")
                || path.startsWith("/v3/api-docs")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Multi-tenant
        String tenantId = CookieUtil.getCookie(CommonConstants.TENANT_HEADER, request);
        TenantContext.setTenant(tenantId != null ? tenantId : CommonConstants.TENANT_DEFAULT);

        // Lấy token từ cookie
        String token = CookieUtil.getCookie(ACCESS_TOKEN, request);
        log.debug("ACCESS_TOKEN in user-service = {}", token);

        if (token == null || token.isEmpty()) {
            ResponseUtils.sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Missing token");
            return;
        }

        try {
            // ✅ TỰ verify JWT bằng TokenService (cùng secret/issuer với JwtTokenManager)
            DecodedJWT jwt = tokenService.getDecodedJWT(token);

            String username = jwt.getSubject();
            if (username == null || username.isBlank()) {
                username = jwt.getClaim("userId").asString();
            }

            // Lấy roles trong claim "roles": ["admin", ...]
            String[] roles = jwt.getClaim("roles").asArray(String.class);
            boolean isAdmin = false;
            if (roles != null) {
                for (String r : roles) {
                    if ("admin".equalsIgnoreCase(r)) {
                        isAdmin = true;
                        break;
                    }
                }
            }
            String guestId = CookieUtil.getCookie("GUEST_ID", request);
            request.setAttribute("guestId", guestId);
            request.setAttribute("userRoles", roles);
            request.setAttribute("isAdmin", isAdmin);
            request.setAttribute("userId", jwt.getClaim("userId").asString());

            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(username, null, Collections.emptyList());
            SecurityContextHolder.getContext().setAuthentication(authToken);

        } catch (Exception e) {
            log.warn("JWT validation failed in user-service: {}", e.getMessage());
            ResponseUtils.sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Invalid token");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
