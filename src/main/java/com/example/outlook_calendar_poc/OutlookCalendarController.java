package com.example.outlook_calendar_poc;

import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/calendar")
@RequiredArgsConstructor
public class OutlookCalendarController {

    private final WebClient webClient = WebClient.builder()
            .baseUrl("https://graph.microsoft.com/v1.0/me")
            .build();

    @GetMapping("/test-login")
    public String testLogin(
            @RegisteredOAuth2AuthorizedClient("microsoft") OAuth2AuthorizedClient authorizedClient) {

        // Print token in console
        System.out.println("Access Token: " + authorizedClient.getAccessToken().getTokenValue());

        return "Token printed in console. Check your backend logs.";
    }

    @GetMapping("/get-token")
    public Object getToken(
            @RegisteredOAuth2AuthorizedClient("microsoft") OAuth2AuthorizedClient authorizedClient) {
        try {
            return authorizedClient.getAccessToken().getTokenValue();
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to get token: " + e.getMessage());
            return error;
        }
    }

    @GetMapping("/me")
    public Object getCurrentUser(
            @RegisteredOAuth2AuthorizedClient("microsoft") OAuth2AuthorizedClient authorizedClient) {
        try {
            Map<String, Object> user = webClient.get()
                    .uri("/")
                    .headers(h -> h.setBearerAuth(authorizedClient.getAccessToken().getTokenValue()))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            return user;
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to get user info: " + e.getMessage());
            return error;
        }
    }



    // 🟢 Create Event
    @PostMapping("/create")
    public Object createEvent(
            @RegisteredOAuth2AuthorizedClient("microsoft") OAuth2AuthorizedClient authorizedClient,
            @RequestBody Map<String, Object> request) {
        try {
            System.out.println("Access Token: " + authorizedClient.getAccessToken().getTokenValue());
            Map<String, Object> body = new HashMap<>();
            body.put("subject", request.get("subject"));
            body.put("start", Map.of(
                    "dateTime", request.get("startTime"),
                    "timeZone", "UTC"));
            body.put("end", Map.of(
                    "dateTime", request.get("endTime"),
                    "timeZone", "UTC"));
            body.put("body", Map.of(
                    "contentType", "HTML",
                    "content", request.get("description")));
            return webClient.post()
                    .uri("/events")
                    .headers(h -> h.setBearerAuth(authorizedClient.getAccessToken().getTokenValue()))
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to create event: " + e.getMessage());
            return error;
        }
    }

    // 🔴 Delete Event
    @DeleteMapping("/{eventId}")
    public Object deleteEvent(
            @RegisteredOAuth2AuthorizedClient("microsoft") OAuth2AuthorizedClient authorizedClient,
            @PathVariable String eventId) {
        try {
            webClient.delete()
                    .uri("/events/" + eventId)
                    .headers(h -> h.setBearerAuth(authorizedClient.getAccessToken().getTokenValue()))
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
            return "Event deleted successfully.";
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to delete event: " + e.getMessage());
            return error;
        }
    }
}
