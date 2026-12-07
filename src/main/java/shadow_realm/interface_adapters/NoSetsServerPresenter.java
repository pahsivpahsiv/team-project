package shadow_realm.interface_adapters;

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
//        NoSetsMessage networkMessage = new NoSetsMessage(outputData.cardMap(),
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
