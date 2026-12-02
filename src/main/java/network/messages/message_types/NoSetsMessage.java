package network.messages.message_types;


import network.messages.ClientMessage;

import java.util.ArrayList;

public record NoSetsMessage(ArrayList<Integer> fieldPositions,
                            ArrayList<Integer> newCards,
                            String errorMessage) implements ClientMessage {}