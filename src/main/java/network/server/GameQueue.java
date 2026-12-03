package network.server;

import interface_adapters.ControllerInterface;
import network.messages.NetworkRequest;
import network.messages.NetworkRequestDecoder;
import network.messages.message_types.MessageType;
import network.shared.GameProcessor;
import network.shared.MessageDestination;
import tools.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.concurrent.DelayQueue;

/**
 * Here's where the main actions are done, and a lot of thread stuff gets initialized
 * I think we should use a DelayedQueue. This basically handles priority based on expiry time.
 * We can just set expiry time to e.g. 200 ms after client timestamp
 * Should think about what we want to actually put in the queue.
 * Is NetworkRequest really the best option, or do we want to rewrap it?
 * Maybe we can toss StartGame use case into the queue when we start a game
 * <p></p>
 * UPDATE: Now that we have a decoder, I think using NetworkRequest is sufficient.
 * Haven't figured out the delay yet.
 *
 */
public class GameQueue implements GameProcessor {
    private final DelayQueue<GameCommand> queue;
    private final CommandFactory commandFactory;
    private final ObjectMapper mapper;

    public GameQueue(HashMap<MessageType, ControllerInterface> controllerMap, CommandFactory commandFactory) {
        this.mapper = new ObjectMapper();
        this.commandFactory = commandFactory;
        this.queue = new DelayQueue<>();
    }

    /**
     * TODO: Handle exceptions and closing.
     */
    @Override
    public void run() {
        try {
            while (true) {
                System.out.println("(GameQueue) Waiting to take new request!");
                GameCommand action = queue.take();
                System.out.println("(GameQueue) Take successful: " + action.toString());
                process(action);
            }
        } catch (InterruptedException _){
            System.out.println("(GameQueue) Run Interrupted");
        }
    }

    /**
     * Runs a game command.
     * @param command GameCommand object from queue.
     */
    private void process(GameCommand command){
        System.out.println("(GameQueue) Processing command!");
        command.run();
        System.out.println("(GameQueue) Command complete!");
    }

    /**
     * Adds a NetworkRequest to queue.
     * TODO: Add delay to requests.
     * @param message JSON representation of the NetworkRequest object.
     */
    public void incomingMessage(String message, int playerId) {
        NetworkRequest request = mapper.readValue(message, NetworkRequest.class);
        System.out.println("(GameQueue) Parsing new request!");
        GameCommand command = commandFactory.convert(request, playerId);
        queue.offer(command);
    }
}
