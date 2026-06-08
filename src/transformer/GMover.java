package transformer;

import shapes.GContinuousShape;
import shapes.GShape;

public class GMover extends GTransformer {

    // attribute
    private int px, py;   // 직전 마우스 좌표

    // constructor
    public GMover(GShape shape) {
        super(shape);
        this.px = 0;
        this.py = 0;
    }

    // methods
    @Override
    public void start(int x, int y) {
        this.px = x;
        this.py = y;
        if (this.shape instanceof GContinuousShape cs) {
            cs.setMoveStart(x, y);
        }
    }

    @Override
    public void keep(int x, int y) {
        // 모든 도형이 move(dx, dy)로 변위를 받도록 통일됨
        int dx = x - this.px;
        int dy = y - this.py;
        this.shape.move(dx, dy);
        this.px = x;
        this.py = y;
    }

    @Override
    public void finish(int x, int y) {
        this.keep(x, y);
    }
}
