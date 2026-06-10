package br.com.agroesfera.irrigation.dto;

import java.time.LocalDateTime;

public class ApiResponse<T> {
    private boolean success;
    private String  message;
    private T       data;
    private LocalDateTime timestamp;

    public ApiResponse() {}

    public ApiResponse(boolean success, String message, T data, LocalDateTime timestamp) {
        this.success   = success;
        this.message   = message;
        this.data      = data;
        this.timestamp = timestamp;
    }

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, null, data, LocalDateTime.now());
    }

    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, message, data, LocalDateTime.now());
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null, LocalDateTime.now());
    }

    // getters/setters
    public boolean isSuccess()            { return success; }
    public void    setSuccess(boolean s)  { this.success = s; }
    public String  getMessage()           { return message; }
    public void    setMessage(String m)   { this.message = m; }
    public T       getData()              { return data; }
    public void    setData(T d)           { this.data = d; }
    public LocalDateTime getTimestamp()              { return timestamp; }
    public void          setTimestamp(LocalDateTime t){ this.timestamp = t; }
}
