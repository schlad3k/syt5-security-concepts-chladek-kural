# Testing Guide - Windpark Portal

## Quick Start Testing

### 1. Start the Application

```bash
# Option 1: Use the run script
./run.sh

# Option 2: Use Gradle directly
./gradlew bootRun

# Option 3: Build and run JAR
./gradlew clean bootJar
java -jar build/libs/windpark-portal.jar
```

The application will start on `http://localhost:8081`

## Manual Testing

### Test 1: Homepage Access (No Authentication Required)

1. Open browser: `http://localhost:8081`
2. **Expected:** You should see the Windpark Portal homepage with a "Zur Anmeldung" button
3. Click the button to go to login page

### Test 2: OAuth2 Social Login (Google)

**Prerequisites:** You need to set up Google OAuth credentials first.

1. Set environment variables:
   ```bash
   export GOOGLE_CLIENT_ID=your-google-client-id
   export GOOGLE_CLIENT_SECRET=your-google-client-secret
   export AUTH_MODE=oauth
   ```

2. Start the application:
   ```bash
   ./gradlew bootRun
   ```

3. Open browser: `http://localhost:8081/login`
4. Click "Mit Google anmelden"
5. **Expected:** 
   - Redirect to Google login page
   - After login, redirect back to `/dashboard`
   - Dashboard shows your name, email, and profile picture

### Test 3: OAuth2 Social Login (GitHub)

1. Set environment variables:
   ```bash
   export GITHUB_CLIENT_ID=your-github-client-id
   export GITHUB_CLIENT_SECRET=your-github-client-secret
   export AUTH_MODE=oauth
   ```

2. Start application and navigate to login page
3. Click "Mit GitHub anmelden"
4. **Expected:** Similar to Google login flow

### Test 5: Active Directory Login

**Prerequisites:** You need access to an Active Directory server.

1. Set environment variables:
   ```bash
   export AUTH_MODE=ldap
   export LDAP_URL=ldap://dc-01.tgm.ac.at:389
   export LDAP_BASE=dc=tgm,dc=ac,dc=at
   export LDAP_USERNAME=cn=readonly,dc=tgm,dc=ac,dc=at
   export LDAP_PASSWORD=your-ldap-password
   ```

2. Start the application:
   ```bash
   ./gradlew bootRun
   ```

3. Open browser: `http://localhost:8081/login`
4. Enter AD credentials in format: `domain\username` (e.g., `tgm\yourusername`)
5. Enter password
6. Click "Anmelden"
7. **Expected:**
   - Successful login redirects to `/dashboard`
   - Dashboard shows username and roles
   - Roles are based on AD group membership

### Test 6: Role-Based Access Control (User Role)

1. Login with a user that has `WINDPARK_USER` role
2. Navigate to: `http://localhost:8081/user/data`
3. **Expected:** Access granted, user area page displayed
4. Navigate to: `http://localhost:8081/admin/panel`
5. **Expected:** Access denied (403), redirected to `/access-denied` page

### Test 7: Role-Based Access Control (Admin Role)

1. Login with a user that has `WINDPARK_ADMIN` role
2. Navigate to: `http://localhost:8081/user/data`
3. **Expected:** Access granted
4. Navigate to: `http://localhost:8081/admin/panel`
5. **Expected:** Access granted, admin panel displayed

### Test 8: Logout Functionality

1. Login to the application
2. Click "Logout" button
3. **Expected:**
   - Redirected to homepage (`/`)
   - Session is cleared
   - Trying to access `/dashboard` redirects to login page

### Test 9: Session Persistence

1. Login to the application
2. Navigate between different pages (`/dashboard`, `/windpark-data`, `/user/data`)
3. **Expected:** Session remains active, no re-authentication required
4. Close browser and reopen
5. **Expected:** Session may persist (depending on browser settings) or require re-login

### Test 10: Invalid Credentials (LDAP)

1. Navigate to login page
2. Enter invalid AD credentials
3. Click "Anmelden"
4. **Expected:**
   - Error message displayed: "Anmeldung fehlgeschlagen"
   - Stay on login page
   - No access to protected resources

## Automated Testing

### Run Unit Tests

```bash
./gradlew test
```

### Run Tests with Coverage

```bash
./gradlew test jacocoTestReport
```

### Run Specific Test Class

```bash
./gradlew test --tests "com.windpark.controller.WindparkControllerTest"
```

### Run Cypress Integration Tests (UI)

These tests use Cypress to perform browser-based integration checks against the running application.

1. Start the application (for example):

```bash
./gradlew bootRun
# or
./run.sh
```

2. In another terminal, install Node dependencies (first time only):

```bash
npm install
```

3. Run the Cypress integration tests:

```bash
# Headed mode (Cypress app)
npm run cypress:open

# Headless mode
npm run cypress:run
```

The Cypress tests assume the application is available at http://localhost:8081 and only cover UI integration flows (not full end-to-end authentication against external providers).

## Testing with cURL

### Test Homepage (No Auth)

```bash
curl http://localhost:8081/
```

### Test Login Page

```bash
curl http://localhost:8081/login
```

### Test Protected Endpoint (Should Redirect)

```bash
curl -v http://localhost:8081/dashboard
```

### Test with Session Cookie

```bash
# First login (this will redirect, capture session cookie)
curl -c cookies.txt -L http://localhost:8081/login

# Then use cookie for protected endpoint
curl -b cookies.txt http://localhost:8081/dashboard
```

## Testing Checklist

- [ ] Homepage accessible without authentication
- [ ] Login page displays correctly
- [ ] OAuth2 Google login works
- [ ] OAuth2 GitHub login works
- [ ] LDAP/AD login works
- [ ] Dashboard displays user information
- [ ] User role can access `/user/data`
- [ ] User role cannot access `/admin/panel`
- [ ] Admin role can access both `/user/data` and `/admin/panel`
- [ ] Logout clears session
- [ ] Invalid credentials show error message
- [ ] Access denied page displays for unauthorized access
- [ ] Session persists across page navigation

## Troubleshooting Tests

### OAuth Login Not Working

1. Check environment variables are set:
   ```bash
   echo $GOOGLE_CLIENT_ID
   echo $GOOGLE_CLIENT_SECRET
   ```

2. Verify OAuth redirect URI matches:
   - Google: `http://localhost:8081/login/oauth2/code/google`
   - GitHub: `http://localhost:8081/login/oauth2/code/github`

3. Check application logs for errors

### LDAP Login Not Working

1. Test LDAP connection:
   ```bash
   ldapsearch -x -H ldap://dc-01.tgm.ac.at:389 \
     -D "cn=readonly,dc=tgm,dc=ac,dc=at" \
     -w password -b "dc=tgm,dc=ac,dc=at" \
     "(objectClass=user)"
   ```

2. Verify environment variables:
   ```bash
   echo $LDAP_URL
   echo $LDAP_BASE
   echo $LDAP_USERNAME
   ```

3. Check network connectivity to AD server
4. Verify user exists in AD and is in correct groups

### Application Won't Start

1. Check Java version:
   ```bash
   java -version  # Should be 17 or higher
   ```

2. Check if port 8081 is available:
   ```bash
   lsof -i :8081
   ```

3. Check application logs:
   ```bash
   ./gradlew bootRun 2>&1 | tee app.log
   ```

## Performance Testing

### Load Test with Apache Bench

```bash
# Install ab if not available
# sudo apt-get install apache2-utils

# Test homepage (100 requests, 10 concurrent)
ab -n 100 -c 10 http://localhost:8081/

# Test login page
ab -n 100 -c 10 http://localhost:8081/login
```

## Security Testing

### Test CSRF Protection

1. Try to submit form without CSRF token
2. **Expected:** Request should be rejected

### Test XSS Protection

1. Try to inject script tags in input fields
2. **Expected:** Scripts should be escaped

### Test SQL Injection (if applicable)

1. Try SQL injection in login fields
2. **Expected:** Input should be sanitized

## Integration Testing

Create integration tests in `src/test/java/com/windpark/`:

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class WindparkControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void testHomepage() throws Exception {
        mockMvc.perform(get("/"))
            .andExpect(status().isOk());
    }
}
```

