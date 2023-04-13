package edu.internet2.tier.shibboleth.admin.ui.security.filter;

import edu.internet2.tier.shibboleth.admin.ui.security.model.User;
import edu.internet2.tier.shibboleth.admin.ui.security.repository.UserRepository;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.util.Optional;

public class NoneRoleFilter implements Filter {
    private final UserRepository userRepository;

    private static final String ROLE_NONE = "ROLE_HONE";

    public NoneRoleFilter(final UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {

    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            Optional<User> user = userRepository.findByUsername(authentication.getName());
            if (user.isPresent()) {
                if (!user.get().getRole().equals(ROLE_NONE)) {
                    chain.doFilter(request, response);
                    return;
                }
            }
        }
        ((HttpServletResponse)response).sendRedirect("/unsecured/error.html");
    }

    @Override
    public void destroy() {

    }
}