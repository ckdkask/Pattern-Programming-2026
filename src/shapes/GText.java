package shapes;

import java.awt.*;
import java.awt.font.TextAttribute;
import java.awt.geom.AffineTransform;
import java.util.HashMap;
import java.util.Map;

public class GText extends G2PointShape {

    // attribute
    private String  text;
    private boolean initialized;

    // constructor
    public GText() {
        super();
        this.shape       = new Rectangle();
        this.text        = "";
        this.initialized = false;
    }

    // setter / getter
    public String getText() { return this.text; }

    public void setText(String text) {
        this.text        = text;
        this.initialized = true;
    }

    // URL 형식이면 링크로 간주한다.
    public boolean isLink() {
        if (this.text == null) return false;
        String t = this.text.trim();
        return t.startsWith("http://") || t.startsWith("https://");
    }

    // methods
    @Override
    public void draw(Graphics2D g) {
        if (this.shape == null) return;

        // 텍스트 영역 가이드 박스
        Color orig = g.getColor();
        g.setColor(Color.LIGHT_GRAY);
        g.draw(this.affineTransform.createTransformedShape(this.shape));

        // 입력된 텍스트 렌더링 (affineTransform 좌표계 안에서)
        if (this.initialized) {
            AffineTransform savedTx = g.getTransform();
            g.transform(this.affineTransform);

            Rectangle r       = this.shape.getBounds();
            Font originalFont = g.getFont();

            if (isLink()) {
                g.setColor(Color.BLUE);
                Map<TextAttribute, Object> attrs = new HashMap<>();
                attrs.put(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON);
                g.setFont(originalFont.deriveFont(attrs));
            } else {
                g.setColor(this.lineColor);
            }

            g.drawString(this.text, r.x + 5, r.y + 20);
            g.setFont(originalFont);
            g.setTransform(savedTx);
        }

        g.setColor(orig);

        // 선택 시 앵커 표시 (부모의 앵커 그리기 재사용)
        if (this.selected) {
            this.drawAnchors(g);
        }
    }
}
