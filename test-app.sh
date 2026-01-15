#!/bin/bash

# Windpark Portal - Quick Test Script
# This script helps you quickly test the application

echo "=========================================="
echo "Windpark Portal - Testing Guide"
echo "=========================================="
echo ""

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Check if application is running
check_app_running() {
    if curl -s http://localhost:8081/ > /dev/null 2>&1; then
        echo -e "${GREEN}✓ Application is running on http://localhost:8081${NC}"
        return 0
    else
        echo -e "${RED}✗ Application is not running${NC}"
        echo "Please start the application first:"
        echo "  ./gradlew bootRun"
        echo "  or"
        echo "  ./run.sh"
        echo "  Application should run on http://localhost:8081"
        return 1
    fi
}

# Test homepage
test_homepage() {
    echo ""
    echo "Testing Homepage..."
    if curl -s http://localhost:8081/ | grep -q "Windpark"; then
        echo -e "${GREEN}✓ Homepage is accessible${NC}"
        return 0
    else
        echo -e "${RED}✗ Homepage test failed${NC}"
        return 1
    fi
}

# Test login page
test_login_page() {
    echo ""
    echo "Testing Login Page..."
    if curl -s http://localhost:8081/login | grep -q "Login\|Anmeldung"; then
        echo -e "${GREEN}✓ Login page is accessible${NC}"
        return 0
    else
        echo -e "${RED}✗ Login page test failed${NC}"
        return 1
    fi
}

# Test protected endpoint
test_protected_endpoint() {
    echo ""
    echo "Testing Protected Endpoint (should redirect)..."
    response=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8081/dashboard)
    if [ "$response" = "302" ] || [ "$response" = "401" ] || [ "$response" = "403" ]; then
        echo -e "${GREEN}✓ Protected endpoint correctly requires authentication (HTTP $response)${NC}"
        return 0
    else
        echo -e "${YELLOW}⚠ Unexpected response code: $response${NC}"
        return 1
    fi
}

# Check environment variables
check_env_vars() {
    echo ""
    echo "Checking Environment Variables..."
    echo ""
    
    if [ -n "$AUTH_MODE" ]; then
        echo -e "${GREEN}✓ AUTH_MODE is set: $AUTH_MODE${NC}"
    else
        echo -e "${YELLOW}⚠ AUTH_MODE not set (default: both)${NC}"
    fi
    
    if [ "$AUTH_MODE" = "oauth" ] || [ "$AUTH_MODE" = "both" ]; then
        if [ -n "$GOOGLE_CLIENT_ID" ]; then
            echo -e "${GREEN}✓ GOOGLE_CLIENT_ID is set${NC}"
        else
            echo -e "${YELLOW}⚠ GOOGLE_CLIENT_ID not set${NC}"
        fi
        
        if [ -n "$GITHUB_CLIENT_ID" ]; then
            echo -e "${GREEN}✓ GITHUB_CLIENT_ID is set${NC}"
        else
            echo -e "${YELLOW}⚠ GITHUB_CLIENT_ID not set${NC}"
        fi
    fi
    
    if [ "$AUTH_MODE" = "ldap" ] || [ "$AUTH_MODE" = "both" ]; then
        if [ -n "$LDAP_URL" ]; then
            echo -e "${GREEN}✓ LDAP_URL is set: $LDAP_URL${NC}"
        else
            echo -e "${YELLOW}⚠ LDAP_URL not set${NC}"
        fi
        
        if [ -n "$LDAP_PASSWORD" ]; then
            echo -e "${GREEN}✓ LDAP_PASSWORD is set${NC}"
        else
            echo -e "${YELLOW}⚠ LDAP_PASSWORD not set${NC}"
        fi
    fi
}

# Main test function
main() {
    echo "Starting tests..."
    echo ""
    
    if ! check_app_running; then
        exit 1
    fi
    
    check_env_vars
    
    test_homepage
    test_login_page
    test_protected_endpoint
    
    echo ""
    echo "=========================================="
    echo "Testing Complete!"
    echo "=========================================="
    echo ""
    echo "Manual Testing Steps:"
    echo "1. Open browser: http://localhost:8081"
    echo "2. Click 'Zur Anmeldung' to go to login page"
    echo "3. Test OAuth login (if configured):"
    echo "   - Click 'Mit Google anmelden'"
    echo "   - Complete OAuth flow"
    echo "   - Verify dashboard shows your info"
    echo "4. Test LDAP login (if configured):"
    echo "   - Enter AD credentials (format: domain\\username)"
    echo "   - Verify login and role-based access"
    echo "5. Test logout functionality"
    echo "6. Test role-based access:"
    echo "   - Try accessing /user/data (requires WINDPARK_USER role)"
    echo "   - Try accessing /admin/panel (requires WINDPARK_ADMIN role)"
    echo ""
    echo "For detailed testing instructions, see TESTING.md"
}

# Run main function
main

