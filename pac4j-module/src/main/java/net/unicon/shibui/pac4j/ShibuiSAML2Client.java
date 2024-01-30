package net.unicon.shibui.pac4j;

import edu.internet2.tier.shibboleth.admin.ui.security.service.UserService;
import net.unicon.shibui.pac4j.authenticator.ShibuiSAML2Authenticator;
import org.pac4j.core.credentials.authenticator.Authenticator;
import org.pac4j.core.profile.definition.CommonProfileDefinition;
import org.pac4j.saml.client.SAML2Client;
import org.pac4j.saml.config.SAML2Configuration;

/**
 * Wrapper/extention of the SAML2Client in order to make creating the SAML2Authenticator, that we need, easier.
 */
public class ShibuiSAML2Client extends SAML2Client {
    private Pac4jConfigurationProperties.SimpleProfileMapping simpleProfileMapping;
    private UserService userService;

    public ShibuiSAML2Client(Pac4jConfigurationProperties pac4jConfigProps, UserService userService) {
        setConfiguration(buildSaml2ConfigFromPac4JConfiguration(pac4jConfigProps));
        this.userService = userService;
        this.simpleProfileMapping = pac4jConfigProps.getSimpleProfileMapping();
    }

    @Override
    protected void setAuthenticatorIfUndefined(Authenticator authenticator) {
        ShibuiSAML2Authenticator authenticatorToUse = new ShibuiSAML2Authenticator(this.authnResponseValidator, this.logoutValidator, this.configuration.getAttributeAsId(), this.configuration.getMappedAttributes(), userService);
        authenticatorToUse.setProfileDefinition(new CommonProfileDefinition(p -> new BetterSAML2Profile(simpleProfileMapping)));
        setAuthenticator(authenticatorToUse);
    }

    private SAML2Configuration buildSaml2ConfigFromPac4JConfiguration(Pac4jConfigurationProperties pac4jConfigProps) {
        SAML2Configuration saml2Config = new SAML2Configuration();
        saml2Config.setKeystorePath(pac4jConfigProps.getKeystorePath());
        saml2Config.setKeystorePassword(pac4jConfigProps.getKeystorePassword());
        saml2Config.setPrivateKeyPassword(pac4jConfigProps.getPrivateKeyPassword());
        saml2Config.setIdentityProviderMetadataPath(pac4jConfigProps.getIdentityProviderMetadataPath());
        saml2Config.setMaximumAuthenticationLifetime(pac4jConfigProps.getMaximumAuthenticationLifetime());
        saml2Config.setServiceProviderEntityId(pac4jConfigProps.getServiceProviderEntityId());
        saml2Config.setServiceProviderMetadataPath(pac4jConfigProps.getServiceProviderMetadataPath());
        saml2Config.setForceServiceProviderMetadataGeneration(pac4jConfigProps.isForceServiceProviderMetadataGeneration());
        saml2Config.setWantsAssertionsSigned(pac4jConfigProps.isWantAssertionsSigned());
        saml2Config.setAttributeAsId(pac4jConfigProps.getSimpleProfileMapping().getUsername());
        saml2Config.setPostLogoutURL(pac4jConfigProps.getPostLogoutURL());
        saml2Config.setAuthnRequestBindingType("urn:oasis:names:tc:SAML:2.0:bindings:HTTP-POST");
        saml2Config.setCallbackUrl(pac4jConfigProps.getCallbackUrl());

        return saml2Config;
    }
}