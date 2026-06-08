package shapes;

import java.awt.geom.*;

abstract public class G2PointShape extends GShape {

    // constructor
    public G2PointShape() {
        super();
    }

    // methods

    // shape(RectangularShape)의 프레임을 x0,y0,x1,y1에 맞게 갱신한다.
    @Override
    protected void updateShape() {
        if (this.shape instanceof RectangularShape rs) {
            int left   = Math.min(this.x0, this.x1);
            int top    = Math.min(this.y0, this.y1);
            int width  = Math.abs(this.x1 - this.x0);
            int height = Math.abs(this.y1 - this.y0);
            rs.setFrame(left, top, width, height);
        }
    }

    /**
     * 크기 조절: 마우스 화면 변위(dx,dy)를 affineTransform 역행렬로
     * 로컬 변위로 변환한 뒤 8방향 앵커 방향에 맞게 shape 프레임을 수정한다.
     */
    @Override
    public void resize(EAnchor anchor, int dx, int dy) {
        if (!(this.shape instanceof RectangularShape rs)) return;

        // 화면 변위를 로컬 변위로 역변환 (회전/스케일 반영, 이동 성분은 무시)
        double[] delta = { dx, dy };
        try {
            this.affineTransform.createInverse().deltaTransform(delta, 0, delta, 0, 1);
        } catch (NoninvertibleTransformException e) {
            // 역변환 불가 시 원본 변위 그대로 사용
        }
        int ldx = (int) delta[0];
        int ldy = (int) delta[1];

        java.awt.Rectangle r = rs.getBounds();
        int left   = r.x;
        int top    = r.y;
        int right  = r.x + r.width;
        int bottom = r.y + r.height;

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
        rs.setFrame(left, top, newW, newH);

        // x0,y0,x1,y1도 shape와 동기화
        this.x0 = left;
        this.y0 = top;
        this.x1 = left + newW;
        this.y1 = top  + newH;
    }
}
