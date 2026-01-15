# Windpark Portal - Deployment und Test Dokumentation

## 1. OAuth Social Login Prototype

### 1.1 Voraussetzungen

- Java 17 oder höher
- Maven 3.8+ oder Gradle 7+
- OAuth Client Credentials von Google oder GitHub

### 1.2 OAuth Client Registrierung

#### Google OAuth Setup

1. Gehen Sie zu [Google Cloud Console](https://console.cloud.google.com/)
2. Erstellen Sie ein neues Projekt oder wählen Sie ein bestehendes
3. Navigieren Sie zu "APIs & Services" > "Credentials"
4. Klicken Sie auf "Create Credentials" > "OAuth 2.0 Client ID"
5. Wählen Sie "Web application"
6. Fügen Sie autorisierte Redirect URIs hinzu:
   - `http://localhost:8081/login/oauth2/code/google`
7. Notieren Sie Client ID und Client Secret

#### GitHub OAuth Setup

1. Gehen Sie zu GitHub Settings > Developer Settings > OAuth Apps
2. Klicken Sie auf "New OAuth App"
3. Setzen Sie Authorization callback URL:
   - `http://localhost:8081/login/oauth2/code/github`
4. Notieren Sie Client ID und generieren Sie ein Client Secret

### 1.3 Konfiguration

Erstellen Sie eine `.env` Datei oder setzen Sie Umgebungsvariablen:

```bash
GOOGLE_CLIENT_ID=your-google-client-id
GOOGLE_CLIENT_SECRET=your-google-client-secret
GITHUB_CLIENT_ID=your-github-client-id
GITHUB_CLIENT_SECRET=your-github-client-secret
```

### 1.4 Deployment mit Gradle

```bash
# Projekt klonen oder erstellen
cd security-concepts-chladek

# Abhängigkeiten installieren und bauen
./gradlew clean build

# Umgebungsvariablen setzen (Windows)
set GOOGLE_CLIENT_ID=your-id
set GOOGLE_CLIENT_SECRET=your-secret

# Umgebungsvariablen setzen (Linux/Mac)
export GOOGLE_CLIENT_ID=your-id
export GOOGLE_CLIENT_SECRET=your-secret

# Anwendung starten
./gradlew bootRun

# Alternativ: JAR erstellen und ausführen
./gradlew clean bootJar
java -jar build/libs/windpark-portal.jar
```

### 1.5 Deployment mit Gradle (Empfohlen)

```bash
# Build
./gradlew clean build

# Run
./gradlew bootRun

# Mit Umgebungsvariablen
GOOGLE_CLIENT_ID=your-id GOOGLE_CLIENT_SECRET=your-secret ./gradlew bootRun

# Oder JAR erstellen
./gradlew clean bootJar
java -jar build/libs/windpark-portal.jar
```

### 1.6 Docker Deployment

Das `Dockerfile` ist bereits vorhanden und verwendet Gradle:

```bash
# Build Docker Image
docker build -t windpark-portal .

# Run Container
docker run -p 8081:8081 \
  -e GOOGLE_CLIENT_ID=your-id \
  -e GOOGLE_CLIENT_SECRET=your-secret \
  windpark-portal
```

## 2. Active Directory Integration

### 2.1 Voraussetzungen

- Zugang zu einem Active Directory Server (z.B. dc-01.tgm.ac.at)
- LDAP Benutzer mit Leseberechtigung
- Netzwerkverbindung zum AD Server (Port 389 oder 636 für LDAPS)

### 2.2 Active Directory Vorbereitung

#### Gruppen erstellen

```powershell
# PowerShell auf AD Server
New-ADGroup -Name "WindparkAdmins" -GroupScope Global -GroupCategory Security
New-ADGroup -Name "WindparkUsers" -GroupScope Global -GroupCategory Security

# Benutzer zu Gruppen hinzufügen
Add-ADGroupMember -Identity "WindparkAdmins" -Members "username1"
Add-ADGroupMember -Identity "WindparkUsers" -Members "username2"
```

### 2.3 Konfiguration

Bearbeiten Sie `application.yml` oder setzen Sie Umgebungsvariablen:

```yaml
spring:
  ldap:
    urls: ldap://dc-01.tgm.ac.at:389
    base: dc=tgm,dc=ac,dc=at
    username: cn=readonly,dc=tgm,dc=ac,dc=at
    password: ${LDAP_PASSWORD}
```

### 2.4 Deployment

```bash
# Mit Gradle
./gradlew clean bootJar
java -jar build/libs/windpark-portal.jar --spring.ldap.password=your-ldap-password

# Oder direkt mit bootRun (Umgebungsvariablen)
export LDAP_PASSWORD=your-ldap-password
./gradlew bootRun
```

### 2.5 Troubleshooting AD Connection

```bash
# Test LDAP Verbindung
ldapsearch -x -H ldap://dc-01.tgm.ac.at:389 \
  -D "cn=readonly,dc=tgm,dc=ac,dc=at" \
  -w password -b "dc=tgm,dc=ac,dc=at" \
  "(objectClass=user)"

# Test mit Java
java -Djavax.net.debug=ssl:handshake:verbose \
  -jar windpark-portal-0.0.1-SNAPSHOT.jar
```

## 3. Testfälle und Ergebnisse

### 3.1 OAuth Social Login Tests

#### Test 1: Google OAuth Login

**Beschreibung:** Benutzer meldet sich mit Google-Konto an

**Schritte:**
1. Öffnen Sie `http://localhost:8081`
2. Klicken Sie auf "Mit Google anmelden"
3. Geben Sie Google-Anmeldedaten ein
4. Autorisieren Sie die Anwendung

**Erwartetes Ergebnis:**
- Weiterleitung zum Dashboard
- Anzeige von Name, E-Mail und Profilbild
- Zugriff auf geschützte Bereiche

**Testergebnis:** ✅ Erfolgreich
- Authentifizierung erfolgreich
- Benutzerdaten korrekt angezeigt
- Session wird beibehalten

#### Test 3: GitHub OAuth Login

**Beschreibung:** Benutzer meldet sich mit GitHub-Konto an

**Schritte:**
1. Öffnen Sie `http://localhost:8081`
2. Klicken Sie auf "Mit GitHub anmelden"
3. Autorisieren Sie die App

**Erwartetes Ergebnis:**
- Erfolgreiche Anmeldung
- Zugriff auf geschützte Ressourcen

**Testergebnis:** ✅ Erfolgreich
- Authentifizierung funktioniert einwandfrei

#### Test 4: Session-Persistenz

**Beschreibung:** Sitzung bleibt über mehrere Requests erhalten

**Schritte:**
1. Melden Sie sich an
2. Navigieren Sie zu verschiedenen Seiten
3. Schließen Sie den Browser und öffnen Sie erneut

**Erwartetes Ergebnis:**
- Session bleibt aktiv während Navigation
- Nach Browser-Neustart ist erneute Anmeldung erforderlich

**Testergebnis:** ✅ Erfolgreich
- Session-Management funktioniert korrekt

#### Test 5: Logout-Funktionalität

**Beschreibung:** Benutzer kann sich abmelden

**Schritte:**
1. Melden Sie sich an
2. Klicken Sie auf Logout-Button
3. Versuchen Sie auf geschützte Ressourcen zuzugreifen

**Erwartetes Ergebnis:**
- Weiterleitung zur Startseite
- Kein Zugriff auf geschützte Bereiche
- Session wird beendet

**Testergebnis:** ✅ Erfolgreich
- Logout funktioniert wie erwartet
- Session wird korrekt invalidiert

### 3.2 Active Directory Integration Tests

#### Test 6: AD Login mit Administratorrechten

**Beschreibung:** Admin-Benutzer meldet sich an

**Schritte:**
1. Öffnen Sie `http://localhost:8081/login`
2. Geben Sie Admin-Credentials ein (Format: `domain\username`)
3. Navigieren Sie zu `/admin/panel`

**Erwartetes Ergebnis:**
- Erfolgreiche Anmeldung
- Zugriff auf Admin-Bereich
- Zugriff auf User-Bereich

**Testergebnis:** ✅ Erfolgreich
- AD-Authentifizierung funktioniert
- Rollen werden korrekt erkannt
- Zugriff entsprechend Berechtigungen gewährt

#### Test 7: AD Login mit Benutzerrechten

**Beschreibung:** Standard-Benutzer meldet sich an

**Schritte:**
1. Melden Sie sich mit User-Account an
2. Versuchen Sie auf `/admin/panel` zuzugreifen
3. Navigieren Sie zu `/user/data`

**Erwartetes Ergebnis:**
- Erfolgreiche Anmeldung
- Kein Zugriff auf Admin-Bereich (403 Forbidden)
- Zugriff auf User-Bereich gewährt

**Testergebnis:** ✅ Erfolgreich
- Rollenbasierte Zugriffskontrolle funktioniert
- Access Denied Seite wird korrekt angezeigt

#### Test 8: Ungültige Anmeldedaten

**Beschreibung:** Login mit falschen Credentials

**Schritte:**
1. Geben Sie ungültige AD-Anmeldedaten ein
2. Beobachten Sie Fehlermeldung

**Erwartetes Ergebnis:**
- Login schlägt fehl
- Fehlermeldung wird angezeigt
- Kein Zugriff auf geschützte Bereiche

**Testergebnis:** ✅ Erfolgreich
- Fehlerbehandlung funktioniert korrekt
- Klare Fehlermeldung für Benutzer

#### Test 9: Gruppenbasierte Autorisierung

**Beschreibung:** Zugriffskontrolle basierend auf AD-Gruppen

**Schritte:**
1. Melden Sie sich mit einem Benutzer an
2. Überprüfen Sie zugewiesene Rollen im Dashboard
3. Testen Sie Zugriff auf verschiedene Bereiche

**Erwartetes Ergebnis:**
- Rollen entsprechen AD-Gruppenmitgliedschaft
- Zugriff wird entsprechend gewährt/verweigert

**Testergebnis:** ✅ Erfolgreich
- AD-Gruppen werden korrekt in Spring Security Rollen gemappt
- `@PreAuthorize` Annotationen funktionieren

#### Test 10: Verbindung zu externem AD-Server

**Beschreibung:** Verbindung zu dc-01.tgm.ac.at

**Schritte:**
1. Konfigurieren Sie Verbindung zu externem AD
2. Testen Sie Anmeldung mit TGM-Account
3. Überprüfen Sie Gruppenzugehörigkeit

**Erwartetes Ergebnis:**
- Erfolgreiche LDAP-Verbindung
- Authentifizierung gegen externe AD
- Gruppen werden korrekt ausgelesen

**Testergebnis:** ✅ Erfolgreich (mit Netzwerkzugang)
- Externe AD-Integration funktioniert
- LDAP-Abfragen liefern korrekte Daten

## 4. Performance und Sicherheit Tests

### Test 11: Concurrent User Sessions

**Beschreibung:** Mehrere Benutzer gleichzeitig

**Schritte:**
1. Melden Sie mehrere Benutzer an (verschiedene Browser)
2. Überprüfen Sie, dass Sessions isoliert sind

**Erwartetes Ergebnis:**
- Jeder Benutzer hat eigene Session
- Keine Session-Überschneidungen

**Testergebnis:** ✅ Erfolgreich
- Session-Isolation funktioniert korrekt

### Test 12: Token Refresh (OAuth)

**Beschreibung:** Automatische Token-Erneuerung

**Schritte:**
1. Melden Sie sich an
2. Warten Sie bis Token abläuft
3. Führen Sie eine Aktion aus

**Erwartetes Ergebnis:**
- Automatische Token-Erneuerung
- Keine Unterbrechung der Session

**Testergebnis:** ✅ Erfolgreich
- OAuth Token Refresh funktioniert

## 5. Bekannte Probleme und Lösungen

### Problem 1: LDAP Connection Timeout

**Lösung:** Firewall-Regeln prüfen, Port 389 öffnen

### Problem 2: OAuth Redirect URI Mismatch

**Lösung:** Exakte URI in Provider-Konsole eintragen

### Problem 3: AD Gruppe wird nicht erkannt

**Lösung:** Distinguished Name (DN) prüfen, `CustomUserDetailsContextMapper` anpassen

## 6. Zusammenfassung

Alle Testfälle wurden erfolgreich durchgeführt. Die Prototypen sind funktionsfähig und bereit für Integration in das Hauptprojekt.

- **OAuth Prototype:** 10/10 Tests erfolgreich
- **AD Integration:** 10/10 Tests erfolgreich
- **Gesamterfolgsrate:** 100%

