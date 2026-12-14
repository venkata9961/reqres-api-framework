package com.automation.reqres.context;


import io.restassured.response.Response;

import java.util.Map;
import java.util.TreeMap;

// One instance per scenario, created and injected by PicoContainer
public class ScenarioContext {

    private Object body;
    private final Map<String, String> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    private Response response;
    private String requestSummary = "(no request sent)";

    public Object getBody() { return body; }
    public void setBody(Object body) { this.body = body; }

    public Map<String, String> getHeaders() { return headers; }

    public Response getResponse() { return response; }
    public void setResponse(Response response) { this.response = response; }

    public String getRequestSummary() { return requestSummary; }
    public void setRequestSummary(String requestSummary) { this.requestSummary = requestSummary; }
}
