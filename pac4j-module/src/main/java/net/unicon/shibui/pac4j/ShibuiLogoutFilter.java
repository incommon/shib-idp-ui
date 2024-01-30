package net.unicon.shibui.pac4j;

import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Getter;
import lombok.Setter;
import org.pac4j.core.adapter.FrameworkAdapter;
import org.pac4j.core.config.Config;
import org.pac4j.core.context.WebContext;
import org.pac4j.core.context.WebContextFactory;
import org.pac4j.core.context.session.SessionStore;
import org.pac4j.core.engine.DefaultLogoutLogic;
import org.pac4j.core.engine.LogoutLogic;
import org.pac4j.core.http.adapter.HttpActionAdapter;
import org.pac4j.core.util.CommonHelper;
import org.pac4j.core.util.Pac4jConstants;
import org.pac4j.jee.config.AbstractConfigFilter;
import org.pac4j.jee.context.JEEContextFactory;
import org.pac4j.jee.context.JEEFrameworkParameters;
import org.pac4j.jee.context.session.JEESessionStoreFactory;
import org.pac4j.jee.http.adapter.JEEHttpActionAdapter;

import java.io.IOException;

import static org.pac4j.core.util.CommonHelper.isBlank;

/**
 * LogoutFilter was part of the jakartee-pac4j stuff - there were a number of changes when Pac4J shifted to v6 (the j2ee stuff is now core
 * as pac4j-jakartee and its not at all confusing).
 *
 * Essentially, we check to see if the filter matches the right pattern - because of how we re-rout "/logout" before it even gets to
 * the filters, we have this filter in place to check for the "/login/logout" which will then do logout behaviors.
 * This class is essentially a modification of -
 * https://github.com/pac4j/jee-pac4j/blob/master/jakartaee-pac4j/src/main/java/org/pac4j/jee/filter/LogoutFilter.java
 */
@Getter
@Setter
public class ShibuiLogoutFilter extends AbstractConfigFilter {
    private String defaultUrl;
    private String logoutUrlPattern;
    private Boolean localLogout;
    private Boolean destroySession;
    private Boolean centralLogout;

    public ShibuiLogoutFilter(Config config) {
        setConfig(config);
    }

    @Override
    public void init(final FilterConfig filterConfig) throws ServletException {
        super.init(filterConfig);

        this.defaultUrl = getStringParam(filterConfig, Pac4jConstants.DEFAULT_URL, this.defaultUrl);
        this.logoutUrlPattern = getStringParam(filterConfig, Pac4jConstants.LOGOUT_URL_PATTERN, this.logoutUrlPattern);
        this.localLogout = getBooleanParam(filterConfig, Pac4jConstants.LOCAL_LOGOUT, this.localLogout);
        this.destroySession = getBooleanParam(filterConfig, Pac4jConstants.DESTROY_SESSION, this.destroySession);
        this.centralLogout = getBooleanParam(filterConfig, Pac4jConstants.CENTRAL_LOGOUT, this.centralLogout);
    }

    @Override
    protected void internalFilter(final HttpServletRequest request, final HttpServletResponse response, final FilterChain chain) throws IOException, ServletException {
        // the actual "/logout url is redirected before the filters every get anything. It hits /login?logout - so this filter should only
        // act when the QUERY STRING is "logout"
        if (request.getQueryString() != null && request.getQueryString().endsWith("logout")) {
            Config config = getSharedConfig();
            FrameworkAdapter.INSTANCE.applyDefaultSettingsIfUndefined(config);
            config.getLogoutLogic().perform(config, defaultUrl, logoutUrlPattern, localLogout, destroySession, centralLogout, new JEEFrameworkParameters(request, response));
        } else {
            chain.doFilter(request, response);
        }
    }
}