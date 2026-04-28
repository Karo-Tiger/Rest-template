package com.example.Rest;


import org.springframework.boot.CommandLineRunner;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;


@Component
public class UserService implements CommandLineRunner {

    private static final String BASE_URL = "http://94.198.50.185:7081/api/users";
    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public void run(String... args) {
        String sessionId = getSessionId();

        String part1 = addUser(sessionId);
        String part2 = updateUser(sessionId);
        String part3 = deleteUser(sessionId);

        String finalCode = part1 + part2 + part3;
        System.out.println("Final code: " + finalCode);
    }

    private String getSessionId() {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

        HttpEntity<String> request = new HttpEntity<>(headers);

        ResponseEntity<String> response =
                restTemplate.exchange(BASE_URL, HttpMethod.GET, request, String.class);

        String cookie = response.getHeaders().getFirst(HttpHeaders.SET_COOKIE);

        if (cookie == null) {
            throw new RuntimeException("Session ID not found");
        }

        return cookie.split(";")[0];
    }

    private String addUser(String sessionId) {
        HttpHeaders headers = createHeaders(sessionId);

        User user = new User(3L, "John", "Stalone", (byte) 23);
        HttpEntity<User> request = new HttpEntity<>(user, headers);

        ResponseEntity<String> response =
                restTemplate.postForEntity(BASE_URL, request, String.class);

        return response.getBody();
    }

    private String updateUser(String sessionId) {
        HttpHeaders headers = createHeaders(sessionId);

        User user = new User(3L, "Dolf", "Loongren", (byte) 34);
        HttpEntity<User> request = new HttpEntity<>(user, headers);

        ResponseEntity<String> response =
                restTemplate.exchange(BASE_URL, HttpMethod.PUT, request, String.class);

        return response.getBody();
    }

    private String deleteUser(String sessionId) {
        HttpHeaders headers = createHeaders(sessionId);
        HttpEntity<String> request = new HttpEntity<>(headers);

        ResponseEntity<String> response =
                restTemplate.exchange(BASE_URL + "/3", HttpMethod.DELETE, request, String.class);

        return response.getBody();
    }

    private HttpHeaders createHeaders(String sessionId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HttpHeaders.COOKIE, sessionId);
        return headers;
    }
}