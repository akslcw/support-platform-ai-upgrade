package com.example.support.ai.missing;

import com.example.support.ai.AiServiceException;
import com.example.support.ai.AiTraceLogging;
import com.example.support.ai.config.AiServiceProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonGenerator;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;

@Component
public class AiMissingInformationClient {
    private final ObjectMapper mapper; private final HttpClient client; private final URI uri; private final java.time.Duration timeout;
    public AiMissingInformationClient(ObjectMapper mapper, AiServiceProperties properties) {
        this.mapper=mapper; this.client=HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).connectTimeout(properties.connectTimeout()).build();
        String base=properties.baseUrl().endsWith("/")?properties.baseUrl().substring(0,properties.baseUrl().length()-1):properties.baseUrl();
        this.uri=URI.create(base+"/api/v1/ai/ticket-missing-information"); this.timeout=properties.requestTimeout();
    }
    public MissingInformationResponse check(MissingInformationRequest input) {
        try {
            String body=mapper.copy().configure(JsonGenerator.Feature.ESCAPE_NON_ASCII, true).writeValueAsString(input); long started=AiTraceLogging.started("missingInformationCheck", "/api/v1/ai/ticket-missing-information");
            HttpRequest request=HttpRequest.newBuilder(uri).timeout(timeout).header("Content-Type","application/json; charset=UTF-8")
                    .header(com.example.support.common.web.TraceIdSupport.HEADER_NAME,AiTraceLogging.currentTraceId()).POST(HttpRequest.BodyPublishers.ofByteArray(body.getBytes(StandardCharsets.UTF_8))).build();
            HttpResponse<String> response=client.send(request,HttpResponse.BodyHandlers.ofString());
            if(response.statusCode()<200||response.statusCode()>=300){ AiTraceLogging.completed("missingInformationCheck","/api/v1/ai/ticket-missing-information","failure",response.statusCode(),started); throw AiServiceException.unexpectedStatus(response.statusCode()); }
            AiTraceLogging.completed("missingInformationCheck","/api/v1/ai/ticket-missing-information","success",response.statusCode(),started);
            var python=mapper.readValue(response.body(), PythonResponse.class);
            return new MissingInformationResponse(python.needsMoreInfo(),python.missingItems(),"AI");
        } catch(HttpTimeoutException e){ throw AiServiceException.timedOut(e); }
        catch(ConnectException e){ throw AiServiceException.connectionFailed(e); }
        catch(InterruptedException e){ Thread.currentThread().interrupt(); throw AiServiceException.connectionFailed(e); }
        catch(JsonProcessingException e){ throw AiServiceException.invalidResponse(e); }
        catch(IOException e){ throw AiServiceException.connectionFailed(e); }
    }
    private record PythonResponse(boolean needsMoreInfo, java.util.List<MissingInformationItem> missingItems) {}
}
