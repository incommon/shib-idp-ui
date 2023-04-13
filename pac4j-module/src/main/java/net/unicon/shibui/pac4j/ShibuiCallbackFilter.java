package net.unicon.shibui.pac4j;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.pac4j.core.config.Config;
import org.pac4j.core.context.WebContext;
import org.pac4j.core.util.FindBest;
import org.pac4j.jee.context.JEEContextFactory;
import org.pac4j.jee.filter.CallbackFilter;

import java.io.IOException;

import static org.pac4j.core.util.CommonHelper.isBlank;

/**
 * CallbackFilter changes between Pac4j versions would not emulate previous behaviors, so roughly the previous logic was incorporated
 * in order to get the behaviors we were seeing before.
 *
 * Essentially, we check to see if the filter matches the right pattern - this should be done by the Spring mechanisms, but the configured filters
 * were still being called in the filter chain, so this logic was re-introduced here.
 */
public class ShibuiCallbackFilter extends CallbackFilter {
    private String suffix = "/callback";

    public ShibuiCallbackFilter(Config config) {
        super(config);
    }

    @Override
    protected void internalFilter(final HttpServletRequest request, final HttpServletResponse response, final FilterChain chain) throws IOException, ServletException {
        final Config config = getSharedConfig();
        final WebContext context = FindBest.webContextFactory(null, config, JEEContextFactory.INSTANCE).newContext(request, response);
        final boolean mustApply = mustApply(context);
        if (mustApply) {
            super.internalFilter(request, response, chain);
        } else {
            chain.doFilter(request, response);
        }
    }

    protected boolean mustApply(final WebContext context) {
        final String path = context.getPath();
        logger.debug("path: {} | suffix: {}", path, suffix);

        if (isBlank(suffix)) {
            return true;
        } else {
            return path != null && path.endsWith(suffix);
        }
    }
}