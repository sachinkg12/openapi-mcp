package com.sg.oamcp.server.http;

import com.sg.oamcp.errors.HttpResponse;
import com.sg.oamcp.paramloc.HttpRequestSpec;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

/** Calls the real HTTP backend via Spring WebClient and returns a plain {@link HttpResponse}. */
public final class HttpBackendInvoker {

    private static final Logger log = LoggerFactory.getLogger(HttpBackendInvoker.class);

    private final WebClient webClient;

    public HttpBackendInvoker(WebClient webClient) {
        this.webClient = webClient;
    }

    public HttpResponse invoke(HttpRequestSpec spec) {
        Map<String, Object> pathVars = new HashMap<>(spec.pathValues());
        WebClient.RequestBodySpec request =
                webClient
                        .method(HttpMethod.valueOf(spec.method()))
                        .uri(
                                uriBuilder -> {
                                    var b = uriBuilder.path(spec.pathTemplate());
                                    for (Map.Entry<String, String> q :
                                            spec.queryValues().entrySet()) {
                                        b = b.queryParam(q.getKey(), q.getValue());
                                    }
                                    return b.build(pathVars);
                                });

        spec.headerValues().forEach(request::header);

        WebClient.RequestHeadersSpec<?> headersSpec = request;
        Object body = spec.body();
        if (body != null) {
            headersSpec = request.contentType(MediaType.APPLICATION_JSON).bodyValue(body);
        }

        try {
            HttpResponse response =
                    headersSpec
                            .exchangeToMono(
                                    resp ->
                                            resp.bodyToMono(String.class)
                                                    .defaultIfEmpty("")
                                                    .map(
                                                            text ->
                                                                    new HttpResponse(
                                                                            resp.statusCode()
                                                                                    .value(),
                                                                            text)))
                            .block();
            log.debug(
                    "Backend {} {} -> {}",
                    spec.method(),
                    spec.pathTemplate(),
                    response == null ? -1 : response.status());
            return response == null ? new HttpResponse(0, "no response") : response;
        } catch (RuntimeException e) {
            log.warn("Backend call failed: {} {}", spec.method(), spec.pathTemplate(), e);
            return new HttpResponse(0, "network error: " + e.getMessage());
        }
    }
}
