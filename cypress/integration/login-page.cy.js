/// <reference types="cypress" />

// Integration-style UI checks for the login page.
// No real OAuth or LDAP authentication is performed.

describe('Login page', () => {
  it('shows social login buttons when enabled', () => {
    cy.visit('/login');

    // Social login section (AUTH_MODE=both by default)
    cy.contains('Anmeldung mit Social Media').should('be.visible');
    cy.contains('a.btn.btn-danger', 'Mit Google anmelden').should('be.visible');
    cy.contains('a.btn.btn-dark', 'Mit GitHub anmelden').should('be.visible');
  });

  it('shows enterprise (LDAP/AD) login form when enabled', () => {
    cy.visit('/login');

    cy.contains('h5', 'Anmeldung mit Unternehmens-Account').should('be.visible');
    cy.get('input#username[name="username"]').should('have.attr', 'placeholder', 'domain\\username');
    cy.get('input#password[name="password"]').should('have.attr', 'type', 'password');
    cy.contains('button.btn.btn-success', 'Anmelden').should('be.visible');
  });

  it('links social login buttons to the correct OAuth2 endpoints', () => {
    cy.visit('/login');

    cy.contains('a.btn.btn-danger', 'Mit Google anmelden')
      .should('have.attr', 'href', '/oauth2/authorization/google');

    cy.contains('a.btn.btn-dark', 'Mit GitHub anmelden')
      .should('have.attr', 'href', '/oauth2/authorization/github');
  });

  it('has a correctly configured LDAP/AD login form', () => {
    cy.visit('/login');

    cy.get('form').within(() => {
      cy.get('input#username')
        .should('have.attr', 'name', 'username')
        .and('have.attr', 'required');

      cy.get('input#password')
        .should('have.attr', 'name', 'password')
        .and('have.attr', 'type', 'password')
        .and('have.attr', 'required');

      cy.get('button[type="submit"]').contains('Anmelden').should('be.visible');

      cy.root()
        .should('have.attr', 'method')
        .then((method) => {
          expect(method.toLowerCase()).to.eq('post');
        });

      cy.root()
        .should('have.attr', 'action')
        .and('match', /\/login$/);
    });
  });

  it('shows an error message when login has failed', () => {
    cy.visit('/login?error');

    cy.get('.alert.alert-danger')
      .should('be.visible')
      .and('contain.text', 'Anmeldung fehlgeschlagen');
  });
});
