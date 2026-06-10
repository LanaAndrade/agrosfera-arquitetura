package br.com.agroesfera.irrigation.dto;

import jakarta.validation.constraints.NotBlank;

public class AuthDTO {

    public static class LoginRequest {
        @NotBlank private String username;
        @NotBlank private String password;

        public LoginRequest() {}
        public LoginRequest(String username, String password) {
            this.username = username; this.password = password;
        }
        public String getUsername() { return username; }
        public void   setUsername(String u) { this.username = u; }
        public String getPassword() { return password; }
        public void   setPassword(String p) { this.password = p; }
    }

    public static class LoginResponse {
        private String token;
        private String type;
        private String username;
        private long   expiresIn;

        public LoginResponse() {}
        public LoginResponse(String token, String type, String username, long expiresIn) {
            this.token = token; this.type = type;
            this.username = username; this.expiresIn = expiresIn;
        }
        public String getToken()     { return token; }
        public void   setToken(String t) { this.token = t; }
        public String getType()      { return type; }
        public void   setType(String t)  { this.type = t; }
        public String getUsername()  { return username; }
        public void   setUsername(String u) { this.username = u; }
        public long   getExpiresIn() { return expiresIn; }
        public void   setExpiresIn(long e)  { this.expiresIn = e; }
    }
}
