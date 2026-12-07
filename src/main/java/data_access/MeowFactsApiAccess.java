package data_access;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import use_case.meow_facts.ApiException;
import use_case.meow_facts.MeowFactsDataAccessInterface;

import java.io.IOException;

public class MeowFactsApiAccess implements MeowFactsDataAccessInterface{
    final OkHttpClient client;
    final String url;
    private final ObjectMapper mapper = new ObjectMapper();

    public MeowFactsApiAccess(){
        this("https://meowfacts.herokuapp.com");
    }
    public MeowFactsApiAccess(String url) {
        this.url = url;
        this.client = new OkHttpClient();
    }

    @Override
    public String getFact() throws ApiException {
        Request request = new Request.Builder()
                .url(url)
                .build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new ApiException("Message Fetch Failed");
            }
            return parseFact(response.body().string());
        } catch(IOException _){
            throw new ApiException("Message Fetch Failed");
        }
    }

    /**
     * Gets the fact out of the API's response, which looks like {"data":["the fact"]}.
     */
    private String parseFact(String json) {
        try {
            JsonNode fact = mapper.readTree(json).path("data").path(0);
            if (!fact.isString()) {
                throw new ApiException("Unexpected Response");
            }
            return fact.stringValue();
        } catch (JacksonException _) {
            throw new ApiException("Unexpected Response");
        }
    }
}
