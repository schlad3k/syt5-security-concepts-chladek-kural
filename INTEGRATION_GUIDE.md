# Windpark Portal - Authentication Integration Guide

## Projektübersicht

Dieses Dokument beschreibt die Integration der entwickelten Authentication-Prototypen in das bestehende Windpark Spring-Boot Projekt.

## Architekturüberblick

```
┌─────────────────────────────────────────────────────────┐
│                  Windpark Portal                        │
│                                                           │
│  ┌──────────────────┐      ┌──────────────────┐        │
│  │   OAuth Login    │      │  AD Integration  │        │
│  │  (Social Media)  │      │   (Enterprise)   │        │
│  └──────────────────┘      └──────────────────┘        │
│           │                          │                   │
│           └──────────┬───────────────┘                  │
│                      │                                   │
│              ┌───────▼────────┐                         │
│              │ Spring Security │                         │
│              └────────────────┘                          │
│                      │                                   │
│         ┌────────────┼────────────┐                     │
│         │            │            │                      │
│    ┌────▼───┐  ┌────▼───┐  ┌────▼───┐                 │
│    │ Google │  │Facebook│  │   AD   │                 │
│    └────────┘  └────────┘  └────────┘                  │
└─────────────────────────────────────────────────────────┘
```

## Integration in bestehendes Projekt

### Schritt 1: Dependencies hinzufügen

Die Dependencies sind bereits in `build.gradle` enthalten:

```gradle
// OAuth2 Client Support
implementation 'org.springframework.boot:spring-boot-starter-oauth2-client'

// LDAP/AD Support
implementation 'org.springframework.security:spring-security-ldap'
implementation 'com.unboundid:unboundid-ldapsdk'

// Security
implementation 'org.springframework.boot:spring-boot-starter-security'
```

### Schritt 2: Konfiguration

Die Konfiguration erfolgt über `application.yml`:

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          google:
            client-id: ${GOOGLE_CLIENT_ID}
            client-secret: ${GOOGLE_CLIENT_SECRET}
            scope: email, profile
  
  ldap:
    urls: ${LDAP_URL:ldap://dc-01.tgm.ac.at:389}
    base: ${LDAP_BASE:dc=tgm,dc=ac,dc=at}
    username: ${LDAP_USERNAME}
    password: ${LDAP_PASSWORD}

windpark:
  authentication:
    mode: ${AUTH_MODE:both} # oauth, ldap, or both
  admin-group: CN=WindparkAdmins,OU=Groups,DC=tgm,DC=ac,DC=at
  user-group: CN=WindparkUsers,OU=Groups,DC=tgm,DC=ac,DC=at
```

### Schritt 3: Security Configuration

Die Security-Konfiguration ist in `SecurityConfig.java` implementiert und unterstützt:
- OAuth2 Login (wenn `authMode=oauth` oder `both`)
- LDAP/AD Login (wenn `authMode=ldap` oder `both`)
- Rollenbasierte Zugriffskontrolle

### Schritt 4: Controller

Der `WindparkController` unterstützt beide Authentifizierungsmethoden:
- OAuth2User für Social Login
- Authentication für LDAP/AD Login

## Deployment-Szenarien

### Szenario 1: Nur Social Login (Community)

```bash
export AUTH_MODE=oauth
export GOOGLE_CLIENT_ID=your-google-id
export GOOGLE_CLIENT_SECRET=your-google-secret
./gradlew bootRun
```

### Szenario 2: Nur Enterprise AD (Intern)

```bash
export AUTH_MODE=ldap
export LDAP_URL=ldap://dc-01.tgm.ac.at:389
export LDAP_USERNAME=cn=readonly,dc=tgm,dc=ac,dc=at
export LDAP_PASSWORD=your-password
./gradlew bootRun
```

### Szenario 3: Beides (Hybrid)

```bash
export AUTH_MODE=both
# Set all OAuth and LDAP environment variables
./gradlew bootRun
```

## Best Practices für Integration

### 1. Rollenmapping

Definieren Sie klare Rollenhierarchien:

```
WINDPARK_ADMIN > WINDPARK_USER > WINDPARK_GUEST
```

### 2. Session Management

Die Session-Verwaltung erfolgt automatisch durch Spring Security. Für erweiterte Konfiguration:

```java
@Configuration
public class SessionConfig {
    @Bean
    public HttpSessionIdResolver httpSessionIdResolver() {
        return HeaderHttpSessionIdResolver.xAuthToken();
    }
}
```

### 3. Audit Logging

Implementieren Sie Logging für Authentifizierungsereignisse:

```java
@Component
public class AuthenticationSuccessHandler implements 
    org.springframework.security.web.authentication.AuthenticationSuccessHandler {
    
    private static final Logger log = LoggerFactory.getLogger(AuthenticationSuccessHandler.class);
    
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, 
                                       HttpServletResponse response, 
                                       Authentication authentication) {
        log.info("User {} logged in via {}", 
            authentication.getName(), 
            authentication.getClass().getSimpleName());
    }
}
```

### 4. Rate Limiting

Implementieren Sie Rate Limiting für Login-Versuche:

```java
@Component
public class LoginAttemptService {
    private final ConcurrentHashMap<String, Integer> attemptsCache = 
        new ConcurrentHashMap<>();
    
    public void loginFailed(String username) {
        attemptsCache.merge(username, 1, Integer::sum);
    }
    
    public boolean isBlocked(String username) {
        return attemptsCache.getOrDefault(username, 0) >= 5;
    }
}
```

## Monitoring und Logging

### Application Insights

```yaml
logging:
  level:
    org.springframework.security: DEBUG
    org.springframework.security.oauth2: DEBUG
    org.springframework.ldap: DEBUG
```

### Health Checks

Spring Boot Actuator ist bereits konfiguriert. Health-Endpoints:
- `/actuator/health` - Allgemeine Health-Informationen
- `/actuator/info` - Anwendungsinformationen

## Sicherheitsempfehlungen

1. **HTTPS erzwingen** - Niemals über HTTP authentifizieren
2. **Secrets Management** - Verwenden Sie Vault oder ähnliche Tools
3. **Token Rotation** - Implementieren Sie automatische Token-Erneuerung
4. **Multi-Factor Authentication** - Erwägen Sie 2FA für Admin-Accounts
5. **Regular Security Audits** - Überprüfen Sie Logs regelmäßig

## Troubleshooting

### Problem: OAuth Redirect funktioniert nicht

**Lösung:** Überprüfen Sie Redirect URIs in Provider-Konsole

### Problem: AD Verbindung schlägt fehl

**Lösung:** Testen Sie Verbindung mit ldapsearch:

```bash
ldapsearch -x -H ldap://dc-01.tgm.ac.at:389 \
  -D "cn=readonly,dc=tgm,dc=ac,dc=at" \
  -w password -b "dc=tgm,dc=ac,dc=at"
```

### Problem: Rollen werden nicht erkannt

**Lösung:** Aktivieren Sie Debug-Logging und überprüfen Sie Gruppenmapping

## Zusammenfassung

Die Integration bietet:

- ✅ Flexible Authentifizierung (OAuth, AD, oder beides)
- ✅ Rollenbasierte Zugriffskontrolle
- ✅ Einfache Konfiguration über Umgebungsvariablen
- ✅ Skalierbare Architektur
- ✅ Produktionsreife Sicherheit

Die Prototypen sind vollständig getestet und bereit für Production Deployment.

