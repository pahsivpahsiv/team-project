package app.scene_builders;

import ui.layout.UIPartition;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

/**
 * The primary builder for the application, scenes implementing ISceneBuilder
 * are built INTO this builder's JFrame holder
 */
public class AppBuilder implements IAppBuilder {
    private JFrame application = null;
    @Override
    public JFrame getApplication() {
        return application;
    }

    public AppBuilder createApplication(){
        application = new JFrame("Set");
        application.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        return this;
    }

    /**
     * Adds basic size parameters to the application
     * @return Builder method
     */
    public AppBuilder setupApplication() {
        application.setPreferredSize(new Dimension(800, 600)); // TODO: make actual size, add fullscreen

        return this;
    }

    public void addRelationalHarms() {
        // TODO: implement sexism?
        // TODO: HR violations
        // TODO: remove this before the presentation
    }

    public JFrame build() {
        return application;
    }

    /**
     * Starts the game and enters the game scene
     */
    public void startGame(){
        System.out.println("Started Game!");
        GameBuilder gameBuilder = new GameBuilder(this);
        // TODO: probably move this to a different class // use case
        SceneLoader.EnterScene(gameBuilder);
    }

    /**
     * Creates a lobby and exposes a joinable link
     */
    public void createLobby(){
        System.out.println("Created lobby!");
        LobbyBuilder lobbyBuilder = new LobbyBuilder(this);
        // TODO: probably move this to a different class // use case
        SceneLoader.EnterScene(lobbyBuilder);
    }

    /**
     * Joins a lobby from an input popup
     */
    public void joinLobby(String url){
        // TODO: implement, probably change input data type
    }

    /**
     * Leaves a joined lobby
     */
    public void leaveLobby(){
        // TODO: implement

        MenuBuilder menuBuilder = new MenuBuilder(this);
        SceneLoader.EnterScene(menuBuilder);
    }

    /**
     * Exits the game oh no!
     */
    public void exitGame(){
        System.out.println("Ended game!");
        application.dispose();
    }
}
