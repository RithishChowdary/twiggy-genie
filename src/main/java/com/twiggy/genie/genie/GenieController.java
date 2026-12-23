package com.twiggy.genie.genie;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/genie")
public class GenieController {
    private final GenieService genieService;

    public GenieController(GenieService genieService) {
        this.genieService = genieService;
    }

    @PostMapping("/chat")
    public GenieDtos.ChatResponse chat(@AuthenticationPrincipal Jwt jwt,
                                       @RequestBody GenieDtos.ChatRequest request) {
        return genieService.chat(jwt, request);
    }
}
