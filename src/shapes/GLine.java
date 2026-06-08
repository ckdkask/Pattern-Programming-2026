package shapes;

import java.awt.*;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;

public class GLine extends GShape {

    // constructor
    public GLine() {
        super();
        this.shape = new Line2D.Float();
    }

    // methods

    // 선분의 두 끝점을 x0,y0,x1,y1에 맞춘다.
    @Override
    protected void updateShape() {
        if (this.shape instanceof Line2D line) {
            line.setLine(this.x0, this.y0, this.x1, this.y1);
        }
    }

    @Override
    public void setLocation1(int x, int y) {
        this.x1 = x;
        this.y1 = y;
        this.updateShape();
    }

    /**
     * 8방향 바운딩 박스 크기 조절.
     * 박스를 앵커 방향으로 조절한 뒤, 기존 박스 대비 비율로 두 끝점을 재매핑하여
     * 선분의 기울기를 유지하면서 크기를 바꾼다.
     */
    @Override
    public void resize(EAnchor anchor, int dx, int dy) {
        if (!(this.shape instanceof Line2D)) return;

        // 화면 변위를 로컬 변위로 역변환
        double[] delta = { dx, dy };
        try {
            this.affineTransform.createInverse().deltaTransform(delta, 0, delta, 0, 1);
        } catch (Exception ignored) {}
        int ldx = (int) delta[0];
        int ldy = (int) delta[1];

        int left   = Math.min(this.x0, this.x1);
        int top    = Math.min(this.y0, this.y1);
        int right   = Math.max(this.x0, this.x1);
        int bottom = Math.max(this.y0, this.y1);

        switch (anchor) {
            case eNW: left  += ldx; top    += ldy; break;
            case eN:                top    += ldy; break;
            case eNE: right += ldx; top    += ldy; break;
            case eW:  left  += ldx;                break;
            case eE:  right += ldx;                break;
            case eSW: left  += ldx; bottom += ldy; break;
            case eS:                bottom += ldy; break;
            case eSE: right += ldx; bottom += ldy; break;
            default: break;
        }

        int newW = Math.max(1, right  - left);
        int newH = Math.max(1, bottom - top);

        int oldLeft = Math.min(this.x0, this.x1);
        int oldTop  = Math.min(this.y0, this.y1);
        int oldW    = Math.max(1, Math.abs(this.x1 - this.x0));
        int oldH    = Math.max(1, Math.abs(this.y1 - this.y0));

        this.x0 = left + (this.x0 - oldLeft) * newW / oldW;
        this.y0 = top  + (this.y0 - oldTop)  * newH / oldH;
        this.x1 = left + (this.x1 - oldLeft) * newW / oldW;
        this.y1 = top  + (this.y1 - oldTop)  * newH / oldH;

        this.updateShape();
    }

    @Override
    public void draw(Graphics2D g) {
        super.draw(g);
    }

    /**
     * 8방향 앵커 / 회전 핸들은 부모와 동일하게 바운딩 박스로 판정하고,
     * 본체(선분 위) 판정만 ptSegDist로 처리한다.
     * (Line2D.contains()는 면적이 0이라 항상 false이므로 부모 구현을 그대로 못 씀)
     */
    @Override
    public EAnchor onShape(int x, int y) {
        if (!(this.shape instanceof Line2D line)) return null;

        Point2D p = new Point(x, y);
        try {
            this.affineTransform.inverseTransform(p, p);
        } catch (Exception ignored) {}

        if (this.selected) {
            Rectangle r = line.getBounds();
            int w  = r.width;
            int h  = r.height;
            int x_ = r.x;
            int y_ = r.y;
            int hs = (int) ANCHOR_WIDTH / 2;

            if (near(p, x_,          y_,          hs)) return EAnchor.eNW;
            if (near(p, x_ + w / 2,  y_,          hs)) return EAnchor.eN;
            if (near(p, x_ + w,      y_,          hs)) return EAnchor.eNE;
            if (near(p, x_ + w,      y_ + h / 2,  hs)) return EAnchor.eE;
            if (near(p, x_ + w,      y_ + h,      hs)) return EAnchor.eSE;
            if (near(p, x_ + w / 2,  y_ + h,      hs)) return EAnchor.eS;
            if (near(p, x_,          y_ + h,      hs)) return EAnchor.eSW;
            if (near(p, x_,          y_ + h / 2,  hs)) return EAnchor.eW;
            if (near(p, x_ + w / 2,  y_ - 30,     hs)) return EAnchor.eRR;
        }

        // 본체 판정: 선분과의 거리가 5px 이내면 이동
        return line.ptSegDist(p.getX(), p.getY()) < 5 ? EAnchor.eMove : null;
    }

    // 점 p가 (cx,cy) 중심의 half 반경 정사각 영역 안에 있는지 판정
    private boolean near(Point2D p, int cx, int cy, int half) {
        return Math.abs(p.getX() - cx) <= half && Math.abs(p.getY() - cy) <= half;
    }
}
