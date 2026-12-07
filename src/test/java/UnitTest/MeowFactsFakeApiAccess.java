package UnitTest;

import use_case.meow_facts.ApiException;
import use_case.meow_facts.MeowFactsDataAccessInterface;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;

public class MeowFactsFakeApiAccess implements MeowFactsDataAccessInterface {

    private boolean success;
    public void prepareFailure(){
        success = false;
    }
    public void prepareSuccess(){
        success = true;
    }
    @Override
    public String getFact() throws ApiException {
        if (success) {
            return "This is a cat fact. (test)";
        } else {
            throw new ApiException("API Call Failed (test)");
        }
    }
}
