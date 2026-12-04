package use_case.regular_end_game;

import network.messages.NetworkMessage;

import java.util.ArrayList;

public record RegularEndGameOutputData(ArrayList<PlayerResult> results,
                                       ArrayList<Integer> winnerIds,
                                       long timePlayed) implements NetworkMessage {

//    private final ArrayList<PlayerResult> results;
//    private final ArrayList<Integer> winnerIds;
//    private final long timePlayed;
//
//
//    public RegularEndGameOutputData(ArrayList<PlayerResult> results,
//                                    ArrayList<Integer> winnerIds,
//                                    long timePlayed) {
//        this.results = results;
//        this.winnerIds = winnerIds;
//        this.timePlayed = timePlayed;
//    }
//
//    public ArrayList<PlayerResult> getResults() {
//        return results;
//    }
//
//    public ArrayList<Integer> getWinnerIds() {
//        return winnerIds;
//    }
//
//    public long getTimePlayed() {
//        return timePlayed;
//    }
}
