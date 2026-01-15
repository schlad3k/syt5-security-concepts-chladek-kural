package com.windpark.Active_Directory.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.ldap.authentication.ad.ActiveDirectoryLdapAuthenticationProvider;
import org.springframework.stereotype.Component;

@Component
@Profile("!integrationtest")
public class AdStartupCheck implements ApplicationRunner {

    private final ActiveDirectoryLdapAuthenticationProvider adProvider;

    // Mit Default-Value "" damit fehlende Env-Variablen den Start nicht abbrechen
    @Value("${AD_USER:}")
    private String adUser;

    @Value("${AD_PASSWORD:}")
    private String adPassword;

    public AdStartupCheck(ActiveDirectoryLdapAuthenticationProvider adProvider) {
        this.adProvider = adProvider;
    }

    @Override
    public void run(ApplicationArguments args) {
        // Optional: Startup-Check komplett überspringen (z.B. lokale Entwicklung ohne VPN)
        String skip = System.getenv("SKIP_AD_STARTUP_CHECK");
        if ("true".equalsIgnoreCase(skip)) {
            return;
        }

        // 1. ENV-Variablen vorhanden?
        if (adUser == null || adUser.isBlank() ||
                adPassword == null || adPassword.isBlank()) {
            // Auf Plattformen ohne AD (z.B. Heroku) nur Warnung ausgeben und Check überspringen
            System.out.println("⚠  AD_STARTUP_CHECK übersprungen: AD_USER/AD_PASSWORD nicht gesetzt.");
            return;
        }
        try {
            // WICHTIG: vollen UPN (z.B. schladek@student.tgm.ac.at) verwenden,
            // nicht nur den Teil vor dem @ abschneiden.
            adProvider.authenticate(
                    new UsernamePasswordAuthenticationToken(adUser, adPassword)
            );
        } catch (Exception e) {
            throw new IllegalStateException(
                    "❌ Active Directory nicht erreichbar – Application startet nicht - Enviroments Variablen: AD_USER & AD_PASSWORD überprüfen oder keine Verbindung zum LDAP Server\n\n\n\n"
            );
        }
    }
}

