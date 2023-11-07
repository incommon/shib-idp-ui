package net.unicon.shibui.pac4j;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.pac4j.core.config.Config;
import org.pac4j.core.context.WebContext;
import org.pac4j.core.context.session.SessionStore;
import org.pac4j.core.engine.DefaultLogoutLogic;
import org.pac4j.core.engine.LogoutLogic;
import org.pac4j.core.http.adapter.HttpActionAdapter;
import org.pac4j.core.util.FindBest;
import org.pac4j.jee.context.JEEContextFactory;
import org.pac4j.jee.context.session.JEESessionStoreFactory;
import org.pac4j.jee.filter.LogoutFilter;
import org.pac4j.jee.http.adapter.JEEHttpActionAdapter;

import java.io.IOException;

import static org.pac4j.core.util.CommonHelper.isBlank;

/**
 * LogoutFilter changes between Pac4j versions would not emulate previous behaviors, so roughly the previous logic was incorporated
 * in order to get the behaviors we were seeing before.
 *
 * Essentially, we check to see if the filter matches the right pattern - this should be done by the Spring mechanisms, but the configured filters
 * were still being called in the filter chain, so this logic was re-introduced here.
 */
public class ShibuiLogoutFilter extends LogoutFilter {
    private final static String SUFFIX = "login"; // "logout" is redirected before we ever hit the filters - sent to /login?logout;

    public ShibuiLogoutFilter(Config config) {
        super(config);
    }

    private boolean mustApply(final WebContext context) {
        final String path = context.getPath();
        logger.debug("path: {} | suffix: {}", path, SUFFIX);

        if (isBlank(SUFFIX)) {
            return true;
        } else {
            return path != null && path.endsWith(SUFFIX);
        }
    }

    @Override
    protected void internalFilter(final HttpServletRequest request, final HttpServletResponse response, final FilterChain chain) throws IOException, ServletException {
        final Config config = getSharedConfig();
        final SessionStore bestSessionStore = FindBest.sessionStoreFactory(null, config, JEESessionStoreFactory.INSTANCE).newSessionStore(request, response);
        final HttpActionAdapter bestAdapter = FindBest.httpActionAdapter(null, config, JEEHttpActionAdapter.INSTANCE);
        final LogoutLogic bestLogic = FindBest.logoutLogic(getLogoutLogic(), config, DefaultLogoutLogic.INSTANCE);

        final WebContext context = FindBest.webContextFactory(null, config, JEEContextFactory.INSTANCE).newContext(request, response);
        if (mustApply(context)) {
            bestLogic.perform(context, bestSessionStore, config, bestAdapter, getDefaultUrl(), getLogoutUrlPattern(), getLocalLogout(), getDestroySession(), getCentralLogout());
        } else {
            chain.doFilter(request, response);
        }
    }
}