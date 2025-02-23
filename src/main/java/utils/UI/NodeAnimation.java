package utils.UI;

import javafx.animation.FadeTransition;
import javafx.scene.Node;
import javafx.util.Duration;

public class NodeAnimation {

    public static void FadeInEffect(Node node) {
            // Fade In Transition
            FadeTransition fadeIn = new FadeTransition(Duration.millis(200), node);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1.0);
            fadeIn.playFromStart();
        }

        public static void FadeOutEffect(Node node) {
            // Fade Out Transition
            FadeTransition fadeOut = new FadeTransition(Duration.millis(200), node);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0);
            fadeOut.playFromStart();
        }
}
