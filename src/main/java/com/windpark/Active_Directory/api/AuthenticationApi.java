package com.windpark.Active_Directory.api;

import com.windpark.Active_Directory.dto.LoginRequestDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestBody;

public interface AuthenticationApi {

    ResponseEntity<Authentication> login(@RequestBody LoginRequestDto loginRequest, HttpServletRequest request, HttpServletResponse response);

    ResponseEntity<String> logout(HttpSession session);

    ResponseEntity<Authentication> getAuthCurrentUser();

    ResponseEntity<Boolean> isLoggedIn();


}
