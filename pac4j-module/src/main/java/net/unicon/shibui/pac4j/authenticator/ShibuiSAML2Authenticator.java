package net.unicon.shibui.pac4j.authenticator;

import edu.internet2.tier.shibboleth.admin.ui.security.service.UserService;
import org.pac4j.core.context.CallContext;
import org.pac4j.core.credentials.Credentials;
import org.pac4j.core.profile.CommonProfile;
import org.pac4j.saml.credentials.authenticator.SAML2Authenticator;
import org.pac4j.saml.logout.impl.SAML2LogoutValidator;
import org.pac4j.saml.profile.api.SAML2ResponseValidator;

import java.util.Map;
import java.util.Optional;

public class ShibuiSAML2Authenticator extends SAML2Authenticator {
    private final UserService userService;

    public ShibuiSAML2Authenticator(SAML2ResponseValidator loginValidator, SAML2LogoutValidator logoutValidator, String attributeAsId, Map<String, String> mappedAttributes, UserService userService) {
        super(loginValidator, logoutValidator, attributeAsId, mappedAttributes);
        this.userService = userService;
    }

    /**
     * After setting up the information for the user from the SAML, add user roles from the DB if they exist
     */
    @Override
    public Optional<Credentials> validate(CallContext ctx, Credentials credentials) {
        Optional<Credentials> validatedCreds = super.validate(ctx, credentials);
        validatedCreds.ifPresent(creds -> {
            CommonProfile profile = (CommonProfile) creds.getUserProfile();
            if (profile == null) {
                return;
            }
            profile.setRoles(userService.getUserRoles(profile.getUsername()));
            creds.setUserProfile(profile);
            userService.updateLoginRecord(profile.getUsername());
        });
        return validatedCreds;
    }
}