package com.example.support.ai;

import com.example.support.ai.dto.AiEchoResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AiDemoClientTest {

    private HttpServer server;

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void echoParsesSuccessfulPythonResponse() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/api/v1/ai/demo/echo", exchange -> {
            byte[] body = """
                    {"message":"测试调用","reply":"已收到：测试调用","service":"python-ai-service"}
                    """.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();

        URI echoUri = URI.create(
                "http://localhost:" + server.getAddress().getPort() + "/api/v1/ai/demo/echo"
        );
        AiDemoClient client = new AiDemoClient(
                new ObjectMapper(),
                HttpClient.newHttpClient(),
                echoUri
        );

        AiEchoResponse response = client.echo("测试调用");

        assertEquals("测试调用", response.message());
        assertEquals("已收到：测试调用", response.reply());
        assertEquals("python-ai-service", response.service());
    }
}
