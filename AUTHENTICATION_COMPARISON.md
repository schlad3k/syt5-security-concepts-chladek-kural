# Vergleich gängiger Authentifizierungssysteme

## 1. Single Sign-On (SSO)

**Beschreibung:** Ermöglicht Benutzern, sich einmal anzumelden und auf mehrere Anwendungen zuzugreifen.

**Vorteile:**
- Verbesserte Benutzererfahrung durch einmalige Anmeldung
- Reduzierte Passwort-Müdigkeit
- Zentrale Verwaltung von Benutzerrechten
- Geringerer administrativer Aufwand

**Nachteile:**
- Single Point of Failure bei Ausfall des SSO-Systems
- Sicherheitsrisiko bei Kompromittierung der Zugangsdaten
- Komplexere Implementierung

**Einsatzgebiete:** Unternehmensumgebungen mit vielen internen Anwendungen, Cloud-Services

## 2. Central Authentication Service (CAS)

**Beschreibung:** Open-Source SSO-Protokoll für Web-Anwendungen, entwickelt von Yale University.

**Vorteile:**
- Ticketbasierte Authentifizierung
- Gut dokumentiert und weit verbreitet
- Unterstützt verschiedene Authentifizierungsmethoden
- Plattformunabhängig

**Nachteile:**
- Zusätzlicher Server erforderlich
- Erhöhte Netzwerklast durch Ticket-Validierung
- Komplexe Konfiguration für Anfänger

**Einsatzgebiete:** Universitäten, Bildungseinrichtungen, größere Unternehmensportale

## 3. OAuth 2.0

**Beschreibung:** Autorisierungsframework, das Drittanwendungen begrenzten Zugriff auf Benutzerressourcen ermöglicht.

**Vorteile:**
- Keine Weitergabe von Passwörtern an Drittanwendungen
- Granulare Berechtigungssteuerung (Scopes)
- Weit verbreitet bei sozialen Netzwerken
- Flexibel für verschiedene Anwendungstypen

**Nachteile:**
- Komplex in der korrekten Implementierung
- Verschiedene Flows können verwirrend sein
- Keine Authentifizierung, nur Autorisierung

**Einsatzgebiete:** Social Login, API-Zugriff, Mobile Apps, Drittanbieter-Integrationen

## 4. Security Assertion Markup Language (SAML)

**Beschreibung:** XML-basierter Standard für den Austausch von Authentifizierungs- und Autorisierungsdaten.

**Vorteile:**
- Starke Sicherheit durch XML-Signaturen
- Detaillierte Benutzerattribute übertragbar
- Etablierter Standard in Unternehmen
- Unterstützt SSO

**Nachteile:**
- Hohe Komplexität durch XML
- Schwergewichtig für mobile Anwendungen
- Steile Lernkurve

**Einsatzgebiete:** Enterprise-Umgebungen, B2B-Anwendungen, Cloud-Service-Föderationen

## 5. Kerberos

**Beschreibung:** Netzwerk-Authentifizierungsprotokoll mit symmetrischer Verschlüsselung und Ticket-System.

**Vorteile:**
- Starke Sicherheit durch Zeitstempel und Verschlüsselung
- Gegenseitige Authentifizierung
- Keine Passwortübertragung im Netzwerk
- Integriert in Active Directory

**Nachteile:**
- Anfällig für Zeitsynchronisationsprobleme
- Komplexe Infrastruktur erforderlich
- Begrenzt auf Netzwerkumgebungen

**Einsatzgebiete:** Windows Active Directory, Unternehmens-Intranet, sichere Netzwerkdienste

## 6. Ticket Granting Ticket (TGT)

**Beschreibung:** Komponente von Kerberos, ermöglicht das Anfordern von Service-Tickets ohne erneute Anmeldung.

**Vorteile:**
- Reduziert Authentifizierungsanfragen
- Verbesserte Performance
- Zentrale Verwaltung

**Nachteile:**
- Zeitlich begrenzte Gültigkeit
- Sicherheitsrisiko bei Diebstahl
- Abhängig von Kerberos-Infrastruktur

**Einsatzgebiete:** Teil von Kerberos-Implementierungen

## Gegenüberstellung nach funktionalen Anforderungen

### Anbindung an bestehende Services

- **Sehr gut:** OAuth, SAML, Kerberos/AD
- **Gut:** CAS
- **Eingeschränkt:** SSO (abhängig von Implementierung)

### Token-Authentifizierung

- **Sehr gut:** OAuth (Access/Refresh Tokens), CAS (Tickets), Kerberos (TGT)
- **Gut:** SAML (Assertions)

### Plattformübergreifende Verwendung

- **Sehr gut:** OAuth (mobile, web, desktop)
- **Gut:** SAML, CAS
- **Eingeschränkt:** Kerberos (primär Netzwerkumgebungen)

## Empfehlung für das Windpark-Portal

### Primär: OAuth 2.0 für soziale Netzwerke (Google, GitHub)

- Breite Unterstützung bei Anbietern
- Einfache Integration mit Spring Boot
- Geringe Einstiegshürde für Benutzer

### Sekundär: LDAP/Active Directory Integration

- Für interne Mitarbeiter und Administratoren
- Rollenbasierte Zugriffskontrolle
- Integration mit bestehender Infrastruktur

## Quellen

- RFC 6749 - The OAuth 2.0 Authorization Framework
- SAML Technical Overview, OASIS Standard
- Kerberos: The Network Authentication Protocol (MIT)
- CAS Protocol Specification (Apereo Foundation)
- Spring Security Documentation
- Microsoft Active Directory Documentation


