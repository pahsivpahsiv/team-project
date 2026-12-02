package app.scene_builders;

import javax.swing.*;

/**
 * An interface shared by AppBuilders and SceneBuilders. Used as a flexible type with SceneLoader.
 */
public interface IAppBuilder {
    public JFrame getApplication(); // TODO: This kind-of runs into problems with the way builders work
}
