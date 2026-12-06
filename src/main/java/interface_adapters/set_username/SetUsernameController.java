package interface_adapters.set_username;

import use_case.set_username.SetUsernameInputBoundary;
import use_case.set_username.SetUsernameInputData;

/**
 * The controller for the Set Username Use Case.
 */
public class SetUsernameController {

    private final SetUsernameInputBoundary setUsernameInteractor;

    public SetUsernameController(SetUsernameInputBoundary setUsernameInteractor) {
        this.setUsernameInteractor = setUsernameInteractor;
    }

    /**
     * Executes the Set Username Use Case.
     *
     * @param username the username of the player
     */
    public void execute(String username) {
        final SetUsernameInputData inputData =
                new SetUsernameInputData(username);

        setUsernameInteractor.execute(inputData);
    }
}
