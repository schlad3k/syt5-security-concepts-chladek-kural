/// <reference types="cypress" />

// These are integration-style UI tests. They assume the Spring Boot app
// is already running on http://localhost:8081 (see TESTING.md).

describe('Homepage', () => {
  it('displays the Windpark landing page with login button', () => {
    cy.visit('/');

    cy.contains('h2', 'Windpark Information Portal').should('be.visible');
    cy.contains('Bitte melden Sie sich an, um auf die Windpark-Daten zuzugreifen.').should('be.visible');

    cy.contains('a.btn.btn-primary', 'Zur Anmeldung')
      .should('be.visible')
      .and('have.attr', 'href', '/login');
  });

  it('navigates to the login page when the login button is clicked', () => {
    cy.visit('/');

    cy.contains('a.btn.btn-primary', 'Zur Anmeldung').click();

    cy.url().should('include', '/login');
    cy.contains('h2', 'Windpark Information Portal').should('be.visible');
  });
});
