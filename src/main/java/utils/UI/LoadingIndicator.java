package utils.UI;

import javafx.animation.RotateTransition;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.util.Duration;

public class LoadingIndicator  {

    public Arc loadingArc;
    private RotateTransition rotate;


    public LoadingIndicator(double radius, Color color, double strokeWidth, double speedSeconds) {
            loadingArc = new Arc();
            loadingArc.setRadiusX(radius);
            loadingArc.setRadiusY(radius);
            loadingArc.setStartAngle(0);
            loadingArc.setLength(270); // 3/4 of a circle
            loadingArc.setStroke(color);
            loadingArc.setStrokeWidth(strokeWidth);
            loadingArc.setFill(Color.TRANSPARENT);
            loadingArc.setType(ArcType.OPEN);

            // Rotation Animation
            rotate = new RotateTransition(Duration.seconds(speedSeconds), loadingArc);
            rotate.setByAngle(360); // Full loop rotation
            rotate.setCycleCount(RotateTransition.INDEFINITE);
            rotate.setInterpolator(javafx.animation.Interpolator.LINEAR);

        }
        public void start(){
            rotate.play();
        }

}
