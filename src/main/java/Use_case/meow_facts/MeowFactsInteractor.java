package use_case.meow_facts;

import data_access.ApiException;
import data_access.MeowFactsDataAccessInterface;
import network.messages.MessageType;
import network.server.outputs.ServerOutputBoundary;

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
