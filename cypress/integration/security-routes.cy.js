/// <reference types="cypress" />

// Integration-style checks around security-related routes. These tests
// intentionally exercise unauthenticated access to verify redirects
// to the custom login page.

describe('Security routes', () => {
  it('redirects unauthenticated users from the dashboard to the login page', () => {
    // First assert the raw HTTP redirect behaviour
    cy.request({
      url: '/dashboard',
      followRedirect: false,
      failOnStatusCode: false,
    }).then((response) => {
      expect(response.status).to.be.oneOf([302, 303, 307, 308]);
      expect(response.headers.location).to.match(/\/login/);
    });

    // Then assert the browser navigation outcome
    cy.visit('/dashboard', { failOnStatusCode: false });
    cy.url().should('include', '/login');
    cy.contains('h2', 'Windpark Information Portal').should('be.visible');
  });

  it('redirects unauthenticated users from protected pages to the login page', () => {
    const protectedPaths = ['/windpark-data', '/user/data', '/admin/panel'];

    protectedPaths.forEach((path) => {
      cy.visit(path, { failOnStatusCode: false });
      cy.url().should('include', '/login');
    });
  });
});
