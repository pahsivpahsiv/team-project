package interface_adapters.meow_facts;

import interface_adapters.ControllerInterface;
import network.messages.NetworkMessage;
import use_case.meow_facts.MeowFactsInputBoundary;

/**
 * The controller for the Meow Facts use case.
 */
public class MeowFactsController implements ControllerInterface {

    private final MeowFactsInputBoundary interactor;


    public MeowFactsController(MeowFactsInputBoundary interactor) {

        this.interactor = interactor;
    }

    /**
     * Ends the game early. Called when the player clicks "End game".
     */
    @Override
    public void execute(NetworkMessage input) {
        interactor.execute();
    }
}
