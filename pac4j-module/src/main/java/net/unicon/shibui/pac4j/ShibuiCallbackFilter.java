package net.unicon.shibui.pac4j;

import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.pac4j.core.adapter.FrameworkAdapter;
import org.pac4j.core.config.Config;
import org.pac4j.core.context.CallContext;
import org.pac4j.core.context.WebContext;
import org.pac4j.core.context.WebContextFactory;
import org.pac4j.core.engine.DefaultCallbackLogic;
import org.pac4j.core.exception.http.FoundAction;
import org.pac4j.core.exception.http.HttpAction;
import org.pac4j.core.exception.http.SeeOtherAction;
import org.pac4j.core.util.CommonHelper;
import org.pac4j.core.util.Pac4jConstants;
import org.pac4j.jee.config.AbstractConfigFilter;
import org.pac4j.jee.context.JEEContextFactory;
import org.pac4j.jee.context.JEEFrameworkParameters;

import java.io.IOException;

import static org.pac4j.core.util.CommonHelper.isBlank;

/**
 * CallbackFilter was part of the jakartee-pac4j stuff - there were a number of changes when Pac4J shifted to v6 (the j2ee stuff is now core
 * as pac4j-jakartee and its not at all confusing).
 *
 * Essentially, we check to see if the filter matches the right pattern - this should be done by the Spring mechanisms, but the configured filters
 * were still being called in the filter chain, so this logic was re-introduced here. This is essentially a copy/expansion of -
 * https://github.com/pac4j/jee-pac4j/blob/master/jakartaee-pac4j/src/main/java/org/pac4j/jee/filter/CallbackFilter.java re-worked a little to match
 * the v6+ pac4j stuff...
 */
public class ShibuiCallbackFilter extends AbstractConfigFilter {
    private String suffix = "/callback";
    private String defaultUrl = "/dashboard";
    private Boolean renewSession;
    private String defaultClient;

    public ShibuiCallbackFilter(Config config) {
        // Added this because we were seeing odd behavior where the favicon request was getting in the mix and the return to the
        // dashboard url was getting lost.
        config.setCallbackLogicIfUndefined(new DefaultCallbackLogic() {
            @Override
            protected HttpAction redirectToOriginallyRequestedUrl(CallContext ctx, String defaultUrl) {
                HttpAction action = super.redirectToOriginallyRequestedUrl(ctx, defaultUrl);
                if (action instanceof SeeOtherAction && ((SeeOtherAction) action).getLocation().contains("favicon")) {
                    return new FoundAction(defaultUrl);
                }
                return action;
            }
        });
        setConfig(config);
    }

    public ShibuiCallbackFilter(Config config, String callbackSuffix) {
        // Added this because we were seeing odd behavior where the favicon request was getting in the mix and the return to the
        // dashboard url was getting lost.
        config.setCallbackLogicIfUndefined(new DefaultCallbackLogic() {
            @Override
            protected HttpAction redirectToOriginallyRequestedUrl(CallContext ctx, String defaultUrl) {
                HttpAction action = super.redirectToOriginallyRequestedUrl(ctx, defaultUrl);
                if (action instanceof SeeOtherAction && ((SeeOtherAction) action).getLocation().contains("favicon")) {
                    return new FoundAction(defaultUrl);
                }
                return action;
            }
        });
        setConfig(config);
        suffix = callbackSuffix;
    }

    @Override
    public void init(final FilterConfig filterConfig) throws ServletException {
        super.init(filterConfig);
        this.renewSession = getBooleanParam(filterConfig, Pac4jConstants.RENEW_SESSION, this.renewSession);
        this.defaultClient = getStringParam(filterConfig, Pac4jConstants.DEFAULT_CLIENT, this.defaultClient);
    }

    @Override
    protected void internalFilter(final HttpServletRequest request, final HttpServletResponse response, final FilterChain chain) throws IOException, ServletException {
        final Config config = getSharedConfig();
        final WebContext context = findBestWebContextFactory(null, config, JEEContextFactory.INSTANCE).newContext(new JEEFrameworkParameters(request, response));
        final boolean mustApply = mustApply(context);
        if (mustApply) {
            mustApplyInternalFilter(request, response, chain);
        } else {
            chain.doFilter(request, response);
        }
    }

    private void mustApplyInternalFilter(final HttpServletRequest request, final HttpServletResponse response, final FilterChain chain) throws IOException, ServletException {
        Config config = getSharedConfig();
        FrameworkAdapter.INSTANCE.applyDefaultSettingsIfUndefined(getSharedConfig());
        config.getCallbackLogic().perform(config, defaultUrl, renewSession, defaultClient, new JEEFrameworkParameters(request, response));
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

    private WebContextFactory findBestWebContextFactory(final WebContextFactory localFactory, final Config config, final WebContextFactory defaultFactory) {
        if (localFactory != null) {
            return localFactory;
        } else if (config != null && config.getWebContextFactory() != null) {
            return config.getWebContextFactory();
        } else {
            CommonHelper.assertNotNull("defaultFactory", defaultFactory);
            return defaultFactory;
        }
    }
}