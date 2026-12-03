package interface_adapters.NewShadowRealm;

import interface_adapters.clientout.NetworkInputBoundary;
import network.messages.message_types.MessageType;
import network.messages.message_types.NoSetsMessage;
import use_case.no_sets.NoSetsOutputBoundary;
import use_case.no_sets.SetsOutputData;
//
//public class NoSetsServerPresenter implements NoSetsOutputBoundary {
//    private final NetworkInputBoundary networkInputBoundary;
//
//    public NoSetsServerPresenter(NetworkInputBoundary networkInputBoundary) {
//        this.networkInputBoundary = networkInputBoundary;
//    }
//
//    @Override
//    public void prepareSuccessView(SetsOutputData outputData) {
//        NoSetsMessage networkMessage = new NoSetsMessage(outputData.field(),
//                outputData.added(), "");
//        networkInputBoundary.sendMessage(
//                MessageType.NO_SETS, networkMessage);
//    }
//
//    @Override
//    public void prepareFailView(String message) {
//        NoSetsMessage networkMessage = new NoSetsMessage(null, null, message);
//        networkInputBoundary.sendMessage(
//                MessageType.NO_SETS, networkMessage);
//    }
//}
