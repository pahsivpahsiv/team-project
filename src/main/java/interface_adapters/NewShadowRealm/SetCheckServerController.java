package interface_adapters.NewShadowRealm;
//
//import interface_adapters.ControllerInterface;
//import network.messages.ClientMessage;
//import network.messages.message_types.SetCheckMessage;
//import use_case.set_check.SetCheckInputBoundary;
//import use_case.set_check.SetCheckInputData;
//
///**
// * The controller for the Set Check Use Case.
// */
//public class SetCheckServerController implements ControllerInterface {
//
//    private final SetCheckInputBoundary interactor;
//
//    public SetCheckServerController(SetCheckInputBoundary setCheckInteractor) {
//        this.interactor = setCheckInteractor;
//    }
//    /**
//     * Executes the Set Check Use Case.
//     *
//     * @param input contains chosen cards to check and
//     */
//    @Override
//    public void execute(ClientMessage input) {
//        if (input.getClass().equals(SetCheckMessage.class)) {
//            SetCheckMessage message = (SetCheckMessage) input;
//            SetCheckInputData cards = new SetCheckInputData(message.cardIds(), message.playerId());
//            interactor.execute(cards);
//        }
//    }
//}
