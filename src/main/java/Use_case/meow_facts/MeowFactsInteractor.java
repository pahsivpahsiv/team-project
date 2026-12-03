package use_case.meow_facts;

import java.io.IOException;

import data_access.ApiException;
import data_access.MeowFactsDataAccessInterface;
import network.messages.message_types.MessageType;
import network.server.outputs.ServerOutputBoundary;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MeowFactsInteractor {
    final ServerOutputBoundary presenter;
    final MeowFactsDataAccessInterface api;
    public MeowFactsInteractor(ServerOutputBoundary presenter, MeowFactsDataAccessInterface api){
        this.presenter = presenter;
        this.api = api;
    }
    public void execute(){
        try {
            String fact = api.getFact();
            presenter.prepareSuccessView(MessageType.MEOW_FACTS_RETURN, new MeowFactsOutputData(fact));
        } catch (ApiException e) {
            presenter.prepareFailView("API ERROR");
        }
    }
}
