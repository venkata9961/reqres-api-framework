package com.automation.reqres.api;

import com.automation.reqres.config.ConfigReader;
import com.automation.reqres.models.UserPayload;
import io.restassured.config.LogConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

import static io.restassured.RestAssured.given;

public final class ReqResClient {

    private static final Deque<Long> SENT_AT = new ArrayDeque<>();
    private static String cachedToken;

    private ReqResClient() { }

    // ---------- core: every request goes through here ----------
    public static Response send(String method, String path, Object body, Map<String, String> headers) {
        Response response = null;
        for (int attempt = 0; attempt < 3; attempt++) {
            throttle();
            RequestSpecification request = buildRequest(headers);
            if (body != null) {
                request.body(body);
            }
            response = request.request(method.toUpperCase(), path);

            if (response.getStatusCode() != 429) {
                return response;
            }
            int seconds = secondsToWait(response);
            System.out.println("429 Too Many Requests. Waiting " + seconds + "s (attempt " + (attempt + 1) + ")");
            sleep(seconds * 1000L);
        }
        return response;
    }

    private static RequestSpecification buildRequest(Map<String, String> extraHeaders) {
        Map<String, String> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        if (extraHeaders != null) {
            headers.putAll(extraHeaders);
        }
        // add the real key unless a test deliberately supplied its own
        if (!headers.containsKey("x-api-key") && ConfigReader.apiKey() != null) {
            headers.put("x-api-key", ConfigReader.apiKey());
        }

        final RequestSpecification request = given()
                .baseUri(ConfigReader.get("baseUri"))
                .basePath(ConfigReader.get("basePath"))
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .config(RestAssuredConfig.config().logConfig(LogConfig.logConfig()
                        .blacklistHeader("x-api-key")
                        .blacklistHeader("Authorization")));
        headers.forEach((name, value) -> request.header(name, value));
        return request;
    }

    // ---------- convenience methods (reusable from steps or plain tests) ----------
    public static Response listUsers(int page) {
        return send("GET", "/users?page=" + page, null, null);
    }

    public static Response getUser(int id) {
        return send("GET", "/users/" + id, null, null);
    }

    public static Response createUser(UserPayload payload) {
        return send("POST", "/users", payload, null);
    }

    public static Response updateUser(int id, UserPayload payload) {
        return send("PUT", "/users/" + id, payload, null);
    }

    public static Response patchUser(int id, UserPayload payload) {
        return send("PATCH", "/users/" + id, payload, null);
    }

    public static Response deleteUser(int id) {
        return send("DELETE", "/users/" + id, null, null);
    }

    public static Response login(String email, String password) {
        return send("POST", "/login", credentials(email, password), null);
    }

    public static Response register(String email, String password) {
        return send("POST", "/register", credentials(email, password), null);
    }

    // log in once, reuse the token for the whole run
    public static synchronized String bearerToken() {
        if (cachedToken == null) {
            cachedToken = login(ConfigReader.get("login.email"), ConfigReader.get("login.password"))
                    .then().statusCode(200)
                    .extract().path("token");
        }
        return cachedToken;
    }

    // a null argument leaves that field out of the JSON
    public static Map<String, Object> credentials(String email, String password) {
        Map<String, Object> body = new HashMap<>();
        if (email != null) body.put("email", email);
        if (password != null) body.put("password", password);
        return body;
    }

    // ---------- rate-limit protection ----------
    private static synchronized void throttle() {
        int max = ConfigReader.getInt("maxRequestsPerMinute");
        long now = System.currentTimeMillis();
        prune(now);
        if (SENT_AT.size() >= max) {
            long wait = 60_000 - (now - SENT_AT.peekFirst()) + 300;
            System.out.println("Throttling: waiting " + (wait / 1000) + "s to respect the rate limit");
            sleep(wait);
            prune(System.currentTimeMillis());
        }
        SENT_AT.addLast(System.currentTimeMillis());
    }

    private static void prune(long now) {
        while (!SENT_AT.isEmpty() && now - SENT_AT.peekFirst() > 60_000) {
            SENT_AT.pollFirst();
        }
    }

    private static int secondsToWait(Response response) {
        for (String header : new String[]{"Retry-After", "Ratelimit-Reset"}) {
            String value = response.getHeader(header);
            if (value != null) {
                try {
                    return Math.min(Integer.parseInt(value.trim()) + 1, 65);
                } catch (NumberFormatException ignored) {
                    // try the next header
                }
            }
        }
        return 30;
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
