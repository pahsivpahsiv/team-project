package interface_adapters.NewShadowRealm;
//
//import interface_adapters.clientout.NetworkInputBoundary;
//import network.messages.message_types.MessageType;
//import network.messages.message_types.SetCheckMessage;
//import use_case.set_check.SetCheckOutputBoundary;
//import use_case.set_check.SetCheckOutputData;
//
//public class SetCheckServerPresenter implements SetCheckOutputBoundary {
//    private final NetworkInputBoundary networkInputBoundary;
//
//    public SetCheckServerPresenter(NetworkInputBoundary networkInputBoundary) {
//        this.networkInputBoundary = networkInputBoundary;
//    }
//
//    @Override
//    public void prepareSuccessView(SetCheckOutputData outputData) {
//        SetCheckMessage message = new SetCheckMessage(outputData.getAdded(),
//                outputData.getId(), "", outputData.getScore(), outputData.getField());
//        networkInputBoundary.sendMessage(
//                MessageType.SET_CHECK, message);
//    }
//
//    @Override
//    public void prepareFailView(String message) {
//        SetCheckMessage networkMessage = new SetCheckMessage(null,
//                0, message, 0, null);
//        networkInputBoundary.sendMessage(
//                MessageType.SET_CHECK, networkMessage);
//
//    }
//}
