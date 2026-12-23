package com.twiggy.genie.auth;

import java.util.List;

public class AuthDtos {
    public record EvaluationTokenRequest(String diet, List<String> allergens, String city, Integer budget) {}
    public record RegisterRequest(String email, String password, String city, String address, String diet,
                                  List<String> allergens, Integer defaultBudget) {}
    public record LoginRequest(String email, String password) {}
    public record TokenResponse(String token) {}
}
