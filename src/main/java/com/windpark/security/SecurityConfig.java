package com.windpark.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.ldap.authentication.ad.ActiveDirectoryLdapAuthenticationProvider;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Value("${spring.ldap.urls}")
    private String ldapUrl;

    @Autowired
    private CustomUserDetailsContextMapper customUserDetailsContextMapper;

    @Value("${windpark.authentication.mode:both}")
    private String authMode;

    @Value("${GOOGLE_CLIENT_ID:}")
    private String googleClientId;

    @Value("${GITHUB_CLIENT_ID:}")
    private String githubClientId;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/error", "/webjars/**", "/css/**", "/js/**").permitAll()
                .requestMatchers("/admin/**").hasRole("WINDPARK_ADMIN")
                .requestMatchers("/user/**").hasAnyRole("WINDPARK_USER", "WINDPARK_ADMIN")
                .anyRequest().authenticated()
            );

        // OAuth Configuration - only if client IDs are provided and mode allows it
        boolean oauthEnabled = ("oauth".equals(authMode) || "both".equals(authMode)) 
            && hasOAuthClientIds();
        
        if (oauthEnabled) {
            http.oauth2Login(oauth2 -> oauth2
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?error=true")
            );
        }

        // LDAP/AD Configuration
        if ("ldap".equals(authMode) || "both".equals(authMode)) {
            http.formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?error=true")
                .permitAll()
            );
        }

        http.logout(logout -> logout
            .logoutSuccessUrl("/")
            .invalidateHttpSession(true)
            .clearAuthentication(true)
            .deleteCookies("JSESSIONID")
            .permitAll()
        )
        .exceptionHandling(ex -> ex
            .accessDeniedPage("/access-denied")
        );

        return http.build();
    }

    @Bean
    public ActiveDirectoryLdapAuthenticationProvider activeDirectoryLdapAuthenticationProvider() {
        ActiveDirectoryLdapAuthenticationProvider provider = 
            new ActiveDirectoryLdapAuthenticationProvider("tgm.ac.at", ldapUrl);
        provider.setConvertSubErrorCodesToExceptions(true);
        provider.setUseAuthenticationRequestCredentials(true);
        // Map AD group memberships (WindparkAdmins/WindparkUsers) to application roles
        provider.setUserDetailsContextMapper(customUserDetailsContextMapper);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        if ("ldap".equals(authMode) || "both".equals(authMode)) {
            // Create a custom AuthenticationManager with AD provider
            return new ProviderManager(Collections.singletonList(
                activeDirectoryLdapAuthenticationProvider()
            ));
        }
        // Default authentication manager for OAuth
        return authConfig.getAuthenticationManager();
    }

    /**
     * Check if at least one OAuth2 client ID is configured
     */
    private boolean hasOAuthClientIds() {
        return (googleClientId != null && !googleClientId.trim().isEmpty())
            || (githubClientId != null && !githubClientId.trim().isEmpty());
    }
}

