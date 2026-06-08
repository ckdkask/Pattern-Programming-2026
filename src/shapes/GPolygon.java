package shapes;

import java.awt.*;
import java.awt.geom.GeneralPath;
import java.util.ArrayList;
import java.util.List;

public class GPolygon extends GShape implements GContinuousShape {

    // attribute
    private List<Point> points;     // 확정된 꼭짓점 목록
    private boolean      finished;  // 다각형 닫힘 여부
    private int          prevX, prevY;  // 이동 기준 좌표
    private int          curX,  curY;   // 미리보기 끝점

    // constructor
    public GPolygon() {
        super();
        this.points   = new ArrayList<>();
        this.finished = false;
        this.prevX    = 0;
        this.prevY    = 0;
        this.curX     = 0;
        this.curY     = 0;
        this.shape    = new GeneralPath();
    }

    // methods
    @Override
    public GPolygon clone() {
        GPolygon clone = (GPolygon) super.clone();
        clone.points = new ArrayList<>();
        for (Point p : this.points) {
            clone.points.add(new Point(p.x, p.y));
        }
        return clone;
    }

    @Override
    public void setLocation0(int x, int y) {
        this.x0 = x;
        this.y0 = y;
        this.points.clear();
        this.points.add(new Point(x, y));
        this.finished = false;
        this.curX = x;
        this.curY = y;
        rebuildShape();
    }

    @Override
    public void setCurrentPoint(int x, int y) {
        this.curX = x;
        this.curY = y;
        rebuildShape();
    }

    @Override
    public void addPoint(int x, int y) {
        this.points.add(new Point(x, y));
        this.curX = x;
        this.curY = y;
        rebuildShape();
    }

    @Override
    public void finish() {
        this.finished = true;
        rebuildShape();
    }

    @Override
    public void setMoveStart(int x, int y) {
        this.prevX = x;
        this.prevY = y;
    }

    // 폴리곤은 점 목록을 직접 관리하므로 변위(dx,dy)로 모든 점을 이동한다.
    @Override
    public void move(int dx, int dy) {
        for (Point p : this.points) {
            p.x += dx;
            p.y += dy;
        }
        this.curX += dx;
        this.curY += dy;
        rebuildShape();
    }

    // 꼭짓점 목록으로 GeneralPath를 재구성한다.
    private void rebuildShape() {
        GeneralPath path = new GeneralPath();
        if (!this.points.isEmpty()) {
            path.moveTo(this.points.get(0).x, this.points.get(0).y);
            for (int i = 1; i < this.points.size(); i++) {
                path.lineTo(this.points.get(i).x, this.points.get(i).y);
            }
            if (this.finished) {
                path.closePath();
            } else {
                path.lineTo(this.curX, this.curY);   // 미리보기 선
            }
        }
        this.shape = path;
    }

    @Override
    public EAnchor onShape(int x, int y) {
        if (this.shape == null || this.points.isEmpty()) return null;
        if (this.shape.contains(x, y)) return EAnchor.eMove;
        // 선분 근접 판정
        for (int i = 0; i < points.size() - 1; i++) {
            Point a = points.get(i);
            Point b = points.get(i + 1);
            if (distToSeg(x, y, a.x, a.y, b.x, b.y) < 5) return EAnchor.eMove;
        }
        return null;
    }

    private double distToSeg(int px, int py, int ax, int ay, int bx, int by) {
        double dx = bx - ax, dy = by - ay;
        double len2 = dx * dx + dy * dy;
        if (len2 == 0) return Math.hypot(px - ax, py - ay);
        double t = Math.max(0, Math.min(1, ((px - ax) * dx + (py - ay) * dy) / len2));
        return Math.hypot(px - (ax + t * dx), py - (ay + t * dy));
    }

    @Override
    public void draw(Graphics2D g) {
        if (this.shape == null) return;
        super.draw(g);   // 외곽선 + (선택 시) 바운딩박스 앵커
    }
}
