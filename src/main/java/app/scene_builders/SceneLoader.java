package app.scene_builders;

import javax.swing.*;

/**
 * Responsible for loading various scenes and starting the application window
 */
public class SceneLoader {
    public static JFrame activeApplication;
    public static JPanel activeMainPanel;

    // TODO: either move this method to a different class or properly create the application in this method
    public static void EnterApplication(IAppBuilder builder) {
        activeApplication = builder.getApplication();
    }

    /**
     * Enters a scene via its builder, unloading the current active scene and overwriting activeMainPanel
     * @param builder The scene to enter
     */
    public static void EnterScene(ISceneBuilder builder) {
        if(activeMainPanel != null)
            activeApplication.remove(activeMainPanel);
        activeMainPanel = builder.builderSequence();
        activeApplication.add(activeMainPanel);

        activeApplication.revalidate();
        activeApplication.repaint();
    }
}
