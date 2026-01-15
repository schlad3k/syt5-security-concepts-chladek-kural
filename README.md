# Windpark Portal - Security Concepts Project

Dieses Projekt implementiert ein Windpark-Informationsportal mit verschiedenen Authentifizierungsmethoden als Teil der Übung EK9.6 Middleware Engineering "Security Concepts".

## Projektübersicht

Das Windpark Portal unterstützt zwei Authentifizierungsmethoden:
1. **OAuth2 Social Login** (Google, GitHub)
2. **Active Directory Integration** (LDAP)

## Voraussetzungen

- Java 17 oder höher
- Gradle 7+ (oder Gradle Wrapper - bereits enthalten)
- Zugang zu einem Active Directory Server (optional, für AD-Integration)
- OAuth Client Credentials (optional, für Social Login)

**Hinweis:** Das Projekt verwendet Gradle als Build-Tool. Der Gradle Wrapper (`./gradlew`) ist bereits enthalten, sodass keine separate Gradle-Installation erforderlich ist. Die `pom.xml` Datei kann als Referenz behalten werden, wird aber nicht mehr verwendet.

## Schnellstart

### 1. Projekt klonen und bauen

```bash
cd security-concepts-chladek

# Mit Gradle Wrapper (empfohlen)
./gradlew clean build

# Oder mit installiertem Gradle
gradle clean build
```

### 2. Umgebungsvariablen konfigurieren

Erstellen Sie eine `.env` Datei oder setzen Sie Umgebungsvariablen:

```bash
# OAuth Configuration (optional)
export GOOGLE_CLIENT_ID=your-google-client-id
export GOOGLE_CLIENT_SECRET=your-google-client-secret
export GITHUB_CLIENT_ID=your-github-client-id
export GITHUB_CLIENT_SECRET=your-github-client-secret

# LDAP/AD Configuration (optional)
export LDAP_URL=ldap://dc-01.tgm.ac.at:389
export LDAP_BASE=dc=tgm,dc=ac,dc=at
export LDAP_USERNAME=cn=readonly,dc=tgm,dc=ac,dc=at
export LDAP_PASSWORD=your-ldap-password

# Authentication Mode: oauth, ldap, or both
export AUTH_MODE=both
```

### 3. Anwendung starten

```bash
# Mit Gradle Wrapper
./gradlew bootRun

# Oder mit installiertem Gradle
gradle bootRun

# Oder verwenden Sie das Start-Skript
./run.sh
```

Die Anwendung ist dann unter `http://localhost:8081` erreichbar.

## Authentifizierungsmodi

### OAuth Mode
Nur Social Login aktivieren:
```bash
export AUTH_MODE=oauth
```

### LDAP Mode
Nur Active Directory Login aktivieren:
```bash
export AUTH_MODE=ldap
```

### Both Mode (Standard)
Beide Methoden aktivieren:
```bash
export AUTH_MODE=both
```

## OAuth Client Setup

### Google OAuth Setup
1. Gehen Sie zu [Google Cloud Console](https://console.cloud.google.com/)
2. Erstellen Sie ein neues Projekt
3. Navigieren Sie zu "APIs & Services" > "Credentials"
4. Erstellen Sie eine OAuth 2.0 Client ID
5. Fügen Sie Redirect URI hinzu: `http://localhost:8081/login/oauth2/code/google`

### GitHub OAuth Setup
1. Gehen Sie zu GitHub Settings > Developer Settings > OAuth Apps
2. Erstellen Sie eine neue OAuth App
3. Setzen Sie Authorization callback URL: `http://localhost:8081/login/oauth2/code/github`

## Active Directory Setup

### Gruppen erstellen (PowerShell)
```powershell
New-ADGroup -Name "WindparkAdmins" -GroupScope Global -GroupCategory Security
New-ADGroup -Name "WindparkUsers" -GroupScope Global -GroupCategory Security

Add-ADGroupMember -Identity "WindparkAdmins" -Members "username1"
Add-ADGroupMember -Identity "WindparkUsers" -Members "username2"
```

## Projektstruktur

```
src/
├── main/
│   ├── java/com/windpark/
│   │   ├── WindparkApplication.java
│   │   ├── controller/
│   │   │   └── WindparkController.java
│   │   ├── security/
│   │   │   ├── SecurityConfig.java
│   │   │   └── CustomUserDetailsContextMapper.java
│   │   └── service/
│   │       └── LdapService.java
│   └── resources/
│       ├── application.yml
│       └── templates/
│           ├── index.html
│           ├── login.html
│           ├── dashboard.html
│           ├── windpark-data.html
│           ├── user-area.html
│           ├── admin-area.html
│           └── access-denied.html
└── test/
```

## Endpunkte

- `/` - Startseite
- `/login` - Login-Seite
- `/dashboard` - Benutzer-Dashboard
- `/windpark-data` - Windpark-Daten (authentifiziert)
- `/user/data` - Benutzerbereich (ROLE_WINDPARK_USER)
- `/admin/panel` - Administratorbereich (ROLE_WINDPARK_ADMIN)
- `/access-denied` - Zugriff verweigert Seite

## Rollen

- `ROLE_WINDPARK_ADMIN` - Vollzugriff auf alle Bereiche
- `ROLE_WINDPARK_USER` - Zugriff auf Benutzerbereich

## Testing

### Quick Test

```bash
# Start the application first (in one terminal)
./gradlew bootRun

# In another terminal, run the test script
./test-app.sh
```

### Manual Testing

1. Open browser: `http://localhost:8081`
2. Navigate to login page
3. Test OAuth or LDAP login
4. Verify dashboard and role-based access

For detailed testing instructions, see `TESTING.md`.

## Dokumentation

Weitere Dokumentation finden Sie in:
- `TESTING.md` - Ausführliche Testanleitung
- `DEPLOYMENT.md` - Deployment-Anleitung und Testfälle
- `INTEGRATION_GUIDE.md` - Integrationsleitfaden
- `AUTHENTICATION_COMPARISON.md` - Vergleich der Authentifizierungssysteme

## Build und Deployment

### Gradle
```bash
# Build
./gradlew clean build

# Run
./gradlew bootRun

# Oder JAR erstellen und ausführen
./gradlew clean bootJar
java -jar build/libs/windpark-portal.jar
```

### Docker
```bash
docker build -t windpark-portal .
docker run -p 8081:8081 \
  -e GOOGLE_CLIENT_ID=your-id \
  -e GOOGLE_CLIENT_SECRET=your-secret \
  windpark-portal
```

### Deployment auf Heroku (Maven)

Heroku erkennt die vorhandene `pom.xml` und baut die Anwendung standardmäßig mit **Maven**.
Die für LDAP/Active Directory benötigten Abhängigkeiten (u.a. `spring-boot-starter-data-ldap`)
sind bereits im POM hinterlegt, so dass der Build auf Heroku funktioniert.

#### AD-Startup-Check

Für die Active-Directory-Integration gibt es einen Startup-Check (`AdStartupCheck`), der beim
Anwendungsstart einmalig versucht, sich mit dem AD zu verbinden. Das Verhalten ist:

- Wenn die Umgebungsvariablen `AD_USER` **und** `AD_PASSWORD` gesetzt sind,
  wird ein echter Login gegen das AD durchgeführt.
- Wenn eine der beiden Variablen fehlt oder leer ist, wird der Check übersprungen und nur
  eine Warnung auf `stdout` ausgegeben, damit die Anwendung z.B. auf Heroku auch ohne
  erreichbares AD starten kann.
- Optional kann der Check komplett deaktiviert werden, indem die Variable
  `SKIP_AD_STARTUP_CHECK=true` gesetzt wird.

#### Beispiel: Heroku Config Vars setzen

Die notwendigen Umgebungsvariablen werden auf Heroku mit `heroku config:set` gesetzt
(z.B. über die CLI). **Trage deine echten Secrets an den mit `{{...}}` markierten Stellen ein.**

```bash path=null start=null
heroku config:set \
  AD_USER='{{AD_USER}}' \
  AD_PASSWORD='{{AD_PASSWORD}}' \
  AUTH_MODE='both' \
  GITHUB_CLIENT_ID='{{GITHUB_CLIENT_ID}}' \
  GITHUB_CLIENT_SECRET='{{GITHUB_CLIENT_SECRET}}' \
  GOOGLE_CLIENT_ID='{{GOOGLE_CLIENT_ID}}' \
  GOOGLE_CLIENT_SECRET='{{GOOGLE_CLIENT_SECRET}}' \
  LDAP_URL='ldap://dc-01.tgm.ac.at:389' \
  LDAP_BASE='dc=tgm,dc=ac,dc=at' \
  LDAP_USERNAME='cn=readonly,dc=tgm,dc=ac,dc=at' \
  LDAP_PASSWORD='{{LDAP_PASSWORD}}' \
  # optional: AD-Startup-Check komplett überspringen (z.B. Demo ohne AD)
  SKIP_AD_STARTUP_CHECK='true' \
  --app <dein-heroku-app-name>
```

## Troubleshooting

### LDAP Connection Timeout
- Überprüfen Sie die Firewall-Regeln
- Stellen Sie sicher, dass Port 389/636 erreichbar ist

### OAuth Redirect URI Mismatch
- Überprüfen Sie die exakte URI in der Provider-Konsole
- Stellen Sie sicher, dass die URI mit der Konfiguration übereinstimmt

### AD Gruppe wird nicht erkannt
- Überprüfen Sie den Distinguished Name (DN)
- Aktivieren Sie Debug-Logging: `logging.level.org.springframework.ldap=DEBUG`

## Lizenz

Dieses Projekt wurde für die Übung EK9.6 Middleware Engineering "Security Concepts" erstellt.

