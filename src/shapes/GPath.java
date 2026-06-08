package shapes;

import java.awt.*;
import java.awt.geom.GeneralPath;
import java.util.ArrayList;
import java.util.List;

public class GPath extends GShape implements GContinuousShape {

    // attribute
    private List<Point> points;
    private int         prevX, prevY;

    // constructor
    public GPath() {
        super();
        this.points = new ArrayList<>();
        this.prevX  = 0;
        this.prevY  = 0;
        this.shape  = new GeneralPath();
    }

    // methods
    @Override
    public GPath clone() {
        GPath clone = (GPath) super.clone();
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
        rebuildShape();
    }

    // 자유곡선은 드래그 경로의 모든 점을 그대로 누적한다.
    @Override
    public void setCurrentPoint(int x, int y) {
        this.addPoint(x, y);
    }

    @Override
    public void addPoint(int x, int y) {
        this.points.add(new Point(x, y));
        this.x1 = x;
        this.y1 = y;
        rebuildShape();
    }

    @Override
    public void finish() {}

    @Override
    public void setMoveStart(int x, int y) {
        this.prevX = x;
        this.prevY = y;
    }

    // 자유곡선도 점 목록을 직접 관리하므로 변위(dx,dy)로 이동한다.
    @Override
    public void move(int dx, int dy) {
        for (Point p : this.points) {
            p.x += dx;
            p.y += dy;
        }
        rebuildShape();
    }

    private void rebuildShape() {
        GeneralPath path = new GeneralPath();
        if (!this.points.isEmpty()) {
            path.moveTo(this.points.get(0).x, this.points.get(0).y);
            for (int i = 1; i < this.points.size(); i++) {
                path.lineTo(this.points.get(i).x, this.points.get(i).y);
            }
        }
        this.shape = path;
    }

    @Override
    public EAnchor onShape(int x, int y) {
        if (this.shape == null) return null;
        if (this.shape.contains(x, y)) return EAnchor.eMove;
        for (int i = 0; i < points.size() - 1; i++) {
            Point a = points.get(i);
            Point b = points.get(i + 1);
            double ddx = b.x - a.x, ddy = b.y - a.y;
            double len2 = ddx * ddx + ddy * ddy;
            if (len2 == 0) continue;
            double t = Math.max(0, Math.min(1, ((x - a.x) * ddx + (y - a.y) * ddy) / len2));
            if (Math.hypot(x - (a.x + t * ddx), y - (a.y + t * ddy)) < 5) return EAnchor.eMove;
        }
        return null;
    }

    @Override
    public void draw(Graphics2D g) {
        if (this.shape == null) return;
        super.draw(g);   // 외곽선 + (선택 시) 바운딩박스 앵커
    }
}
