package interface_adapters.NewShadowRealm;
//
//import use_case.set_username.SetUsernameInputBoundary;
//import use_case.set_username.SetUsernameInputData;
//import interface_adapters.ControllerInterface;
//import network.messages.NetworkMessage;
//import network.messages.message_types.SetUsernameMessage;
//
//    public class SetUsernameController implements ControllerInterface {
//
//        private final SetUsernameInputBoundary setUsernameInteractor;
//
//        public SetUsernameController(SetUsernameInputBoundary setUsernameInteractor) {
//            this.setUsernameInteractor = setUsernameInteractor;
//        }
//
//        @Override
//        public void execute(NetworkMessage input) {
//            if (!(input instanceof SetUsernameMessage)) {
//                throw new IllegalArgumentException("Expected SetUsernameMessage");
//            }
//
//            SetUsernameMessage message = (SetUsernameMessage) input;
//            execute(message.username());
//        }
//
//        public void execute(String username) {
//            final SetUsernameInputData inputData =
//                    new SetUsernameInputData(username);
//
//            setUsernameInteractor.execute(inputData);
//        }
//    }
