package network.shared;

import network.messages.MessageType;
import network.messages.NetworkMessage;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.Delayed;
import java.util.concurrent.TimeUnit;

public record GameCommand(Runnable runnable,
                          int playerId, long timeStamp, long delay, MessageType type) implements Delayed {
    public void run() {
        runnable.run();
    }

//    public NetworkMessage getInputData() {
//        return inputData;
//    }

    /**
     * From Delay interface.
     * @param unit the time unit
     * @return the remaining delay
     */
    @Override
    public long getDelay(@NotNull TimeUnit unit) {
        // returns the difference between the execution time (stamp + delay) and current time
        long diff = (timeStamp + delay) - System.currentTimeMillis();
        return unit.convert(diff, TimeUnit.MILLISECONDS);
    }

    /**
     * From Delay interface.
     * @param o the object to be compared.
     * @return the delay difference (int)
     */
    @Override
    public int compareTo(@NotNull Delayed o) {
        long diff = this.getDelay(TimeUnit.MILLISECONDS) - o.getDelay(TimeUnit.MILLISECONDS);
        return (int) diff;
    }
}
