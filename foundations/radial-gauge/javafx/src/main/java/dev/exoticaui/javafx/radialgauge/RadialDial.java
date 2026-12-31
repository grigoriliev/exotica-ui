package dev.exoticaui.javafx.radialgauge;

import javafx.beans.value.ObservableDoubleValue;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.transform.Affine;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;

import java.util.Objects;

/**
 * Unmanaged square drawing surface for use on the JavaFX Application Thread.
 * Angles are clockwise degrees from up. Supply fresh unparented artwork and
 * add the returned nodes to the dial in paint order. Close when the skin retires.
 */
public final class RadialDial extends Group implements AutoCloseable {
    public static final double SIZE = 1000;
    public static final double CENTER = SIZE / 2;

    private final Affine fit = new Affine();
    private final Rotate rotation = new Rotate();
    private boolean closed;

    /** Follows the supplied finite angle directly, with no interpolation. */
    public RadialDial(ObservableDoubleValue needleAngle) {
        setManaged(false);
        getTransforms().add(fit);
        rotation.angleProperty().bind(Objects.requireNonNull(needleAngle));
    }

    /** Centers the dial in the finite content rectangle. Nonpositive space collapses it. */
    public void fit(double x, double y, double width, double height) {
        if (!Double.isFinite(x) || !Double.isFinite(y)
                || !Double.isFinite(width) || !Double.isFinite(height)) {
            throw new IllegalArgumentException("Expected a finite content rectangle");
        }
        double side = Math.max(0, Math.min(width, height));
        fit.setToTransform(side / SIZE, 0, x + (width - side) / 2,
                0, side / SIZE, y + (height - side) / 2);
    }

    /** Rotates artwork about its local origin and places that origin at the pivot. */
    public static Group atAngle(double angle, Node artwork) {
        return rotated(new Rotate(angle), artwork);
    }

    private static Group rotated(Rotate rotation, Node artwork) {
        var group = new Group(artwork);
        group.getTransforms().addAll(new Translate(CENTER, CENTER), rotation);
        return group;
    }

    /** Centers upright artwork on a polar point, tracking changes to layout bounds. */
    public static Group atPolar(double angle, double radius, Node artwork) {
        double radians = Math.toRadians(angle);
        double x = CENTER + radius * Math.sin(radians);
        double y = CENTER - radius * Math.cos(radians);
        var group = new Group(artwork);
        artwork.layoutBoundsProperty().subscribe(bounds -> {
            group.setLayoutX(x - bounds.getCenterX());
            group.setLayoutY(y - bounds.getCenterY());
        });
        return group;
    }

    /** Open unfilled arc. The caller supplies the stroke. */
    public static Arc arc(double radius, double startAngle, double sweepAngle) {
        var arc = new Arc(CENTER, CENTER, radius, radius, 90 - startAngle, -sweepAngle);
        arc.setType(ArcType.OPEN);
        arc.setFill(null);
        return arc;
    }

    /** Pivot-relative artwork with outer translations available for fixed offsets. */
    public Group needle(Node profile) {
        if (closed) throw new IllegalStateException("Dial closed");
        return rotated(rotation, profile);
    }

    /** Freezes all profiles at their last angle and releases the angle source. */
    @Override public void close() {
        rotation.angleProperty().unbind();
        closed = true;
    }
}
