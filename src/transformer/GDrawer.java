package transformer;

import shapes.GContinuousShape;
import shapes.GShape;

public class GDrawer extends GTransformer {

    // constructor
    public GDrawer(GShape shape) {
        super(shape);
    }

    // methods
    @Override
    public void start(int x, int y) {
        this.shape.setLocation0(x, y);
        this.shape.setLocation1(x, y);
    }

    @Override
    public void keep(int x, int y) {
        if (this.shape instanceof GContinuousShape cs) {
            cs.setCurrentPoint(x, y);
        } else {
            this.shape.setLocation1(x, y);
        }
    }

    @Override
    public void cont(int x, int y) {
        if (this.shape instanceof GContinuousShape cs) {
            cs.addPoint(x, y);   // 폴리곤 꼭짓점 추가
        }
    }

    @Override
    public void finish(int x, int y) {
        if (this.shape instanceof GContinuousShape cs) {
            cs.finish();
        } else {
            this.shape.setLocation1(x, y);
        }
    }
}
