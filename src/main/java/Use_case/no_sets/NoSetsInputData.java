package use_case.no_sets;

import network.messages.NetworkMessage;

import java.util.ArrayList;

public record NoSetsInputData(ArrayList<Integer> inputData) implements NetworkMessage {
}
