package use_case.set_username;

import network.messages.NetworkMessage;

/**
     * Output Data for the Username Use Case.
     */
    public class SetUsernameOutputData implements NetworkMessage {

        private final String username;

        public SetUsernameOutputData(String username) {
            this.username = username;
        }

        public String getUsername() {
            return username;
        }

    }
