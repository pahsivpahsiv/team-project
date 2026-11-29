package data_access;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import use_case.meow_facts.MeowFactsOutputData;

import java.io.IOException;

public class MeowFactsApiAccess implements MeowFactsDataAccessInterface{
    final OkHttpClient client;
    final String url;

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
            return response.body().string();
        } catch(IOException _){
            throw new ApiException("Message Fetch Failed");
        }
    }
}
