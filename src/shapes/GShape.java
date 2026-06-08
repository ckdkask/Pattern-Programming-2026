package shapes;

import java.awt.*;
import java.awt.geom.*;
import java.io.Serializable;

abstract public class GShape implements Cloneable, Serializable {

    // attribute
    private static final long serialVersionUID = 1L;

    public enum EAnchor {
        eNW, eN, eNE, eE, eSE, eS, eSW, eW, eRR, eMove, eResize
    }

    protected final float ANCHOR_WIDTH;
    protected final float ANCHOR_HEIGHT;

    protected int x0, y0, x1, y1;
    protected boolean selected;
    protected Shape shape;
    protected AffineTransform affineTransform;
    protected Color lineColor;   // 선(외곽선) 색상

    // constructor
    public GShape() {
        this.ANCHOR_WIDTH    = 10;
        this.ANCHOR_HEIGHT   = 10;
        this.x0              = 0;
        this.y0              = 0;
        this.x1              = 0;
        this.y1              = 0;
        this.selected        = false;
        this.shape           = null;
        this.affineTransform = new AffineTransform();
        this.lineColor       = Color.BLACK;   // 기본 선 색상
    }

    // setter / getter
    public AffineTransform getAffineTransform()        { return this.affineTransform; }
    public void setAffineTransform(AffineTransform at)  { this.affineTransform = at; }
    public Shape   getShape()                           { return this.shape; }
    public boolean isSelected()                         { return this.selected; }
    public void    setSelected(boolean selected)        { this.selected = selected; }
    public int getX0()                                  { return this.x0; }
    public int getY0()                                  { return this.y0; }
    public int getX1()                                  { return this.x1; }
    public int getY1()                                  { return this.y1; }
    public Color getLineColor()                         { return this.lineColor; }
    public void  setLineColor(Color lineColor)          { this.lineColor = lineColor; }

    // methods
    @Override
    public GShape clone() {
        try {
            GShape cloned = (GShape) super.clone();
            // shape 깊은 복사 — 모든 Shape 타입(사각형/타원, 선, 경로)을 안전하게 복제
            if (this.shape instanceof RectangularShape rs) {
                cloned.shape = (Shape) rs.clone();
            } else if (this.shape instanceof Line2D line) {
                cloned.shape = (Line2D) line.clone();
            } else if (this.shape instanceof Path2D path) {
                cloned.shape = (Shape) path.clone();
            }
            cloned.affineTransform = (AffineTransform) this.affineTransform.clone();
            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }

    // 앵커 좌표를 중심으로 하는 작은 타원(앵커 핸들)을 생성한다.
    private Ellipse2D getAnchor(int x, int y) {
        return new Ellipse2D.Float(
                x - ANCHOR_WIDTH  / 2,
                y - ANCHOR_HEIGHT / 2,
                ANCHOR_WIDTH,
                ANCHOR_HEIGHT
        );
    }

    /**
     * 마우스 좌표(x,y)를 affineTransform 역행렬로 로컬 좌표로 변환한 뒤
     * 8방향 앵커 / 회전 핸들 / 도형 내부 여부를 판정한다.
     */
    public EAnchor onShape(int x, int y) {
        if (this.shape == null) return null;

        Point p = new Point(x, y);
        try {
            this.affineTransform.inverseTransform(p, p);
        } catch (NoninvertibleTransformException e) {
            e.printStackTrace();
        }

        if (this.selected) {
            Rectangle r  = this.shape.getBounds();
            int w  = r.width;
            int h  = r.height;
            int x_ = r.x;
            int y_ = r.y;

            if (getAnchor(x_,          y_         ).contains(p.x, p.y)) return EAnchor.eNW;
            if (getAnchor(x_ + w / 2,  y_         ).contains(p.x, p.y)) return EAnchor.eN;
            if (getAnchor(x_ + w,       y_         ).contains(p.x, p.y)) return EAnchor.eNE;
            if (getAnchor(x_ + w,       y_ + h / 2 ).contains(p.x, p.y)) return EAnchor.eE;
            if (getAnchor(x_ + w,       y_ + h     ).contains(p.x, p.y)) return EAnchor.eSE;
            if (getAnchor(x_ + w / 2,  y_ + h     ).contains(p.x, p.y)) return EAnchor.eS;
            if (getAnchor(x_,           y_ + h     ).contains(p.x, p.y)) return EAnchor.eSW;
            if (getAnchor(x_,           y_ + h / 2 ).contains(p.x, p.y)) return EAnchor.eW;
            if (getAnchor(x_ + w / 2,  y_ - 30    ).contains(p.x, p.y)) return EAnchor.eRR;
        }

        if (this.shape.contains(p.x, p.y)) return EAnchor.eMove;
        return null;
    }

    /**
     * affineTransform이 적용된 도형을 그린다.
     * selected이면 8방향 앵커 + 회전 핸들도 함께 그린다.
     */
    public void draw(Graphics2D g) {
        if (this.shape == null) return;
        g.setColor(this.lineColor);   // 선 색상 적용
        g.draw(this.affineTransform.createTransformedShape(this.shape));
        if (this.selected) {
            this.drawAnchors(g);
        }
    }

    // 8방향 앵커(파랑) + 회전 핸들(초록)을 affineTransform 변환을 적용해 그린다.
    protected void drawAnchors(Graphics2D g) {
        Rectangle r = this.shape.getBounds();
        int w  = r.width;
        int h  = r.height;
        int x  = r.x;
        int y  = r.y;

        Color orig = g.getColor();
        g.setColor(Color.BLUE);
        g.draw(affineTransform.createTransformedShape(getAnchor(x,          y         )));
        g.draw(affineTransform.createTransformedShape(getAnchor(x + w / 2,  y         )));
        g.draw(affineTransform.createTransformedShape(getAnchor(x + w,      y         )));
        g.draw(affineTransform.createTransformedShape(getAnchor(x + w,      y + h / 2 )));
        g.draw(affineTransform.createTransformedShape(getAnchor(x + w,      y + h     )));
        g.draw(affineTransform.createTransformedShape(getAnchor(x + w / 2,  y + h     )));
        g.draw(affineTransform.createTransformedShape(getAnchor(x,          y + h     )));
        g.draw(affineTransform.createTransformedShape(getAnchor(x,          y + h / 2 )));
        g.setColor(Color.GREEN.darker());
        g.draw(affineTransform.createTransformedShape(getAnchor(x + w / 2,  y - 30    )));
        g.setColor(orig);
    }

    // 변환 인터페이스

    // 그리기 시작: 로컬 좌표 시작점 설정 후 shape 프레임 갱신
    public void setLocation0(int x, int y) {
        this.x0 = x;
        this.y0 = y;
        this.x1 = x;
        this.y1 = y;
        this.updateShape();
    }

    // 그리기 진행: 로컬 좌표 끝점 설정 후 shape 프레임 갱신
    public void setLocation1(int x, int y) {
        this.x1 = x;
        this.y1 = y;
        this.updateShape();
    }

    // shape 객체의 프레임을 x0,y0,x1,y1에 맞게 갱신 (하위 클래스에서 재정의)
    protected void updateShape() {}

    // 이동: affineTransform에 translate(dx,dy)를 누적 (로컬 좌표는 불변)
    public void move(int dx, int dy) {
        this.affineTransform.translate(dx, dy);
    }

    // 크기 조절: 하위 클래스가 재정의
    public void resize(EAnchor anchor, int dx, int dy) {}

    // 화면상 실제 중심점 (affineTransform 이동 성분 반영) — 회전 중심 계산용
    public Point2D getScreenCenter() {
        if (this.shape == null) return new Point2D.Double(0, 0);
        Rectangle r = this.shape.getBounds();
        Point2D center = new Point2D.Double(r.getCenterX(), r.getCenterY());
        return this.affineTransform.transform(center, null);
    }
}
