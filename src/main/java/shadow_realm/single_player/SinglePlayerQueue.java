package shadow_realm.single_player;

/**
 * Single-player version of GameQueue.
 */
//public class SinglePlayerQueue implements Runnable {
//
//    private final BlockingQueue<SinglePlayerMessage> queue;
//    private final HashMap<MessageType, ControllerInterface> controllerMap;
//
//    public SinglePlayerQueue(BlockingQueue<SinglePlayerMessage> queue, HashMap<MessageType, ControllerInterface> controllerMap) {
//        this.queue = queue;
//        this.controllerMap = controllerMap;
//    }
//
//    public void run() {
//        try {
//            while (true) {
//                SinglePlayerMessage action = queue.take();
//                process(action);
//            }
//        } catch (InterruptedException _){
//
//        }
//    }
//    private void process(SinglePlayerMessage action){
//        controllerMap.get(action.type()).execute(action.data());
//    }
//
//    public void incomingMessage(SinglePlayerMessage message) {
//        queue.add(message);
//    }
//}
