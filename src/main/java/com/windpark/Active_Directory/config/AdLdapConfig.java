package com.windpark.Active_Directory.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.ldap.repository.config.EnableLdapRepositories;

/**
 * Minimal LDAP repository configuration adapted for the Windpark project.
 *
 * This enables Spring Data LDAP repositories in the {@code com.windpark.Active_Directory.repository}
 * package so that {@code UserRepository} and {@code GroupRepository} work with the
 * LDAP connection configured via {@code spring.ldap.*} properties in {@code application.yml}.
 *
 * Authentication itself is handled by {@link com.windpark.security.SecurityConfig}.
 */
@Configuration
@EnableLdapRepositories(basePackages = "com.windpark.Active_Directory.repository")
public class AdLdapConfig {
}
