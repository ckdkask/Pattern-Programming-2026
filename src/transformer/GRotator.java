package transformer;

import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import shapes.GShape;

public class GRotator extends GTransformer {

    // attribute
    private double          startAngle;     // 드래그 시작 각도
    private AffineTransform baseTransform;  // 드래그 시작 시점 변환 (누적 방지 기준)

    // constructor
    public GRotator(GShape shape) {
        super(shape);
        this.startAngle    = 0.0;
        this.baseTransform = null;
    }

    // methods
    @Override
    public void start(int x, int y) {
        Point2D center  = this.shape.getScreenCenter();
        this.startAngle = Math.atan2(y - center.getY(), x - center.getX());
        this.baseTransform = (AffineTransform) shape.getAffineTransform().clone();
    }

    @Override
    public void keep(int x, int y) {
        // 기준 변환 기준의 화면 중심을 구함
        Rectangle r = this.shape.getShape().getBounds();
        Point2D localCenter  = new Point2D.Double(r.getCenterX(), r.getCenterY());
        Point2D screenCenter = this.baseTransform.transform(localCenter, null);

        double currentAngle = Math.atan2(
            y - screenCenter.getY(),
            x - screenCenter.getX()
        );
        double delta = currentAngle - this.startAngle;

        // 기준 변환에 delta만큼 회전을 합성 (로컬 중심 기준)
        AffineTransform newTx = new AffineTransform(this.baseTransform);
        newTx.rotate(delta, localCenter.getX(), localCenter.getY());
        this.shape.setAffineTransform(newTx);
    }

    @Override
    public void finish(int x, int y) {
        this.keep(x, y);
    }
}
