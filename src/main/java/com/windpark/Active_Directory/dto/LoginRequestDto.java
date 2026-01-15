package com.windpark.Active_Directory.dto;

import lombok.Data;

@Data
public class LoginRequestDto {
    private String username; // Email or just the part before @
    private String password;
    private Boolean simulate;
}
