package interface_adapters.NewShadowRealm;
//
//import interface_adapters.ControllerInterface;
//import network.messages.ClientMessage;
//import network.messages.message_types.NoSetsMessage;
//import use_case.no_sets.NoSetsInputBoundary;
//
///**
// * The controller for the No Sets Use Case.
// */
//public class NoSetsServerController implements ControllerInterface {
//
//    private final NoSetsInputBoundary noSetsInteractor;
//
//    public NoSetsServerController(NoSetsInputBoundary noSetsInteractor) {
//        this.noSetsInteractor = noSetsInteractor;
//    }
//
//    /**
//     * Executes the No Sets Use Case.
//     * @param input contains the current state of the field.
//     */
//    @Override
//    public void execute(ClientMessage input) {
//        if (input.getClass().equals(NoSetsMessage.class)) {
//            NoSetsMessage realInput = (NoSetsMessage) input;
//            noSetsInteractor.execute(realInput.fieldPositions());
//        }
//    }
//}
