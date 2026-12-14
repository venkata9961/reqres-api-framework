package com.automation.reqres.explorer;


import com.automation.reqres.api.ReqResClient;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.Map;

public class ApiExplorer {

    @Test
    public void exploreUncertainEndpoints() {
        show("GET  /users/23 (missing user)", ReqResClient.send("GET", "/users/23", null, null));
        show("GET  /invalid-endpoint", ReqResClient.send("GET", "/invalid-endpoint", null, null));
        show("GET  /users/abc (invalid id)", ReqResClient.send("GET", "/users/abc", null, null));
        show("POST /login with no body", ReqResClient.send("POST", "/login", null, null));
        show("POST /users with no body", ReqResClient.send("POST", "/users", null, null));
        show("GET  /users/2 with INVALID api key",
                ReqResClient.send("GET", "/users/2", null, Map.of("x-api-key", "invalid_key_for_testing")));
    }

    private void show(String label, Response response) {
        String body = response.asString();
        System.out.println("\n=== " + label + " ===");
        System.out.println("Status: " + response.getStatusCode());
        System.out.println("Body  : " + (body.length() > 300 ? body.substring(0, 300) + "..." : body));
    }
}
