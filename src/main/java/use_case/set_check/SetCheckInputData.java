package use_case.set_check;

import network.messages.NetworkMessage;

import java.util.ArrayList;

/**
 * Input data from the controller to the use case.
 *
 * @param cards The cards chosen by player on the field.
 * @param id    The id of the player who chose the cards.
 */
public record SetCheckInputData(ArrayList<Integer> cards, int id) implements NetworkMessage {

}
