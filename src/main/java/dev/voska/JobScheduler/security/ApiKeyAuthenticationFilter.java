
package dev.voska.JobScheduler.security;

import dev.voska.JobScheduler.entity.ClientApplication;
import dev.voska.JobScheduler.entity.enums.ApplicationState;
import dev.voska.JobScheduler.repository.ClientApplicationRepository;
import dev.voska.JobScheduler.util.ApiKeyGenerator;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private final ClientApplicationRepository clientApplicationRepository;

    public ApiKeyAuthenticationFilter(ClientApplicationRepository clientApplicationRepository) {
        this.clientApplicationRepository = clientApplicationRepository;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();

        return !path.equals("/api/jobs")
                && !path.startsWith("/api/jobs/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String apiKey = request.getHeader("X-API-Key");

        if (apiKey == null || apiKey.length() != 43) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String apiKeyHash = ApiKeyGenerator.hashApiKey(apiKey);

        Optional<ClientApplication> application =
                clientApplicationRepository.findByApiKeyHash(apiKeyHash);

        if (application.isEmpty()
                || application.get().getApplicationState()
                != ApplicationState.ACTIVE) {

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        ClientApplication client = application.get();

        ClientApplicationPrincipal principal =
                new ClientApplicationPrincipal(
                        client.getId(),
                        client.getName()
                );

        UsernamePasswordAuthenticationToken authentication =
                UsernamePasswordAuthenticationToken.authenticated(
                        principal,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_CLIENT"))
                );

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        filterChain.doFilter(request, response);
    }
}
