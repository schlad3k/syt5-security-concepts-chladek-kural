package com.windpark.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;

import java.util.ArrayList;
import java.util.List;

/**
 * Conditionally configure OAuth2 clients only when client IDs are provided.
 * This prevents the "Client id must not be empty" and "registrations cannot be empty" errors.
 */
@Configuration
public class ConditionalOAuth2ClientConfiguration {

    @Value("${GOOGLE_CLIENT_ID:}")
    private String googleClientId;

    @Value("${GOOGLE_CLIENT_SECRET:}")
    private String googleClientSecret;

    @Value("${GITHUB_CLIENT_ID:}")
    private String githubClientId;

    @Value("${GITHUB_CLIENT_SECRET:}")
    private String githubClientSecret;

    @Value("${HEROKU_APP_NAME:localhost}")
    private String appName;

    private ClientRegistration googleClientRegistration() {
        String redirectUri;

        if ("localhost".equals(appName)) {
            redirectUri = "http://localhost:8080/login/oauth2/code/google";
        } else {
            redirectUri = "https://" + appName + ".herokuapp.com/login/oauth2/code/google";
        }

        return CommonOAuth2Provider.GOOGLE.getBuilder("google")
                .clientId(googleClientId)
                .clientSecret(googleClientSecret)
                .redirectUri(redirectUri)
                .build();
    }

    /**
     * Only create ClientRegistrationRepository if at least one OAuth client ID is provided.
     * This prevents errors when OAuth2 is not configured.
     */
    @Bean
    @ConditionalOnExpression("!'${GOOGLE_CLIENT_ID:}'.isEmpty() || !'${GITHUB_CLIENT_ID:}'.isEmpty()")
    public ClientRegistrationRepository clientRegistrationRepository() {
        List<ClientRegistration> registrations = new ArrayList<>();

        // Only add Google if client ID is provided
        if (googleClientId != null && !googleClientId.trim().isEmpty()) {
            registrations.add(ClientRegistration.withRegistrationId("google")
                .clientId(googleClientId)
                .clientSecret(googleClientSecret)
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
                .scope("email", "profile")
                .authorizationUri("https://accounts.google.com/o/oauth2/v2/auth")
                .tokenUri("https://www.googleapis.com/oauth2/v4/token")
                .userInfoUri("https://www.googleapis.com/oauth2/v3/userinfo")
                .userNameAttributeName("sub")
                .build());
        }

        // Only add GitHub if client ID is provided
        if (githubClientId != null && !githubClientId.trim().isEmpty()) {
            registrations.add(ClientRegistration.withRegistrationId("github")
                .clientId(githubClientId)
                .clientSecret(githubClientSecret)
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
                .scope("user:email", "read:user")
                .authorizationUri("https://github.com/login/oauth/authorize")
                .tokenUri("https://github.com/login/oauth/access_token")
                .userInfoUri("https://api.github.com/user")
                .userNameAttributeName("id")
                .build());
        }

        // This should never be empty due to the @ConditionalOnExpression check
        return new InMemoryClientRegistrationRepository(registrations);
    }
}

