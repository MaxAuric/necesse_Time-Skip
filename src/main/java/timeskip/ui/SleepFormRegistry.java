package timeskip.ui;

import necesse.engine.network.client.Client;
import necesse.engine.window.GameWindow;
import necesse.engine.window.WindowManager;
import necesse.gfx.forms.presets.containerComponent.SleepContainerForm;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Tracks the TimeSkipBedPanel attached to each SleepContainerForm instance.
 */
public class SleepFormRegistry {

    private static final Map<SleepContainerForm, TimeSkipBedPanel> PANELS =
            Collections.synchronizedMap(new WeakHashMap<>());

    public static void attachPanel(SleepContainerForm sleepForm, Client client) {
        if (sleepForm == null || client == null) {
            return;
        }
        TimeSkipBedPanel panel = new TimeSkipBedPanel(client);
        sleepForm.components.addComponent(panel);
        PANELS.put(sleepForm, panel);

        GameWindow window = WindowManager.getWindow();
        if (window != null) {
            panel.updatePosition(sleepForm, window);
        }
    }

    public static void repositionPanel(SleepContainerForm sleepForm, GameWindow window) {
        if (sleepForm == null || window == null) {
            return;
        }
        TimeSkipBedPanel panel = PANELS.get(sleepForm);
        if (panel != null) {
            panel.updatePosition(sleepForm, window);
        }
    }
}
