package transformer;

import shapes.GShape;

public class GScaler extends GTransformer {

    // attribute
    private GShape.EAnchor anchor;   // 드래그 중인 앵커 방향
    private int px, py;              // 직전 마우스 좌표

    // constructor
    public GScaler(GShape shape, GShape.EAnchor anchor) {
        super(shape);
        this.anchor = anchor;
        this.px     = 0;
        this.py     = 0;
    }

    // methods
    @Override
    public void start(int x, int y) {
        this.px = x;
        this.py = y;
    }

    @Override
    public void keep(int x, int y) {
        int dx = x - this.px;
        int dy = y - this.py;
        this.shape.resize(this.anchor, dx, dy);
        this.px = x;
        this.py = y;
    }

    @Override
    public void finish(int x, int y) {}
}
