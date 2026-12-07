package network.shared;

import network.messages.NetworkRequest;
import network.server.outputs.ServerBroadcasterManager;
import network.server.outputs.ServerOutputBoundary;
import tools.jackson.databind.ObjectMapper;

import java.util.concurrent.BlockingQueue;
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
public class GameQueue implements Runnable {
    private final BlockingQueue<GameCommand> queue;
    private final CommandFactory commandFactory;
    private final ServerBroadcasterManager broadcastManager;

    public GameQueue(CommandFactory commandFactory, BlockingQueue<GameCommand> implementation, ServerBroadcasterManager broadcastManager) {
        this.broadcastManager = broadcastManager;
        this.commandFactory = commandFactory;
        this.queue = implementation;
    }
    public GameQueue(CommandFactory commandFactory, BlockingQueue<GameCommand> implementation) {
        this(commandFactory, implementation, null);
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
        if (broadcastManager != null){
            broadcastManager.setCurrentMessageType(command.type());
        }
        command.run();
        System.out.println("(GameQueue) Command complete!");
    }

    /**
     * Converts incoming message into NetworkRequest and then GameCommand, then adds it to queue.
     *
     */
    public void incomingMessage(NetworkRequest request, int playerId) {
        System.out.println("(GameQueue) Parsing new request!");
        GameCommand command = commandFactory.convert(request, playerId);
        queue.offer(command);
    }
}
