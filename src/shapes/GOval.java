package shapes;

import java.awt.*;
import java.awt.geom.Ellipse2D;

public class GOval extends G2PointShape {

    // constructor
    public GOval() {
        super();
        this.shape = new Ellipse2D.Float();
    }

    // methods
    @Override
    public void draw(Graphics2D g) {
        super.draw(g);
    }
}
