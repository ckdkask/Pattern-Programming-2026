package menus;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import Frame.GDrawingPanel;

public class GColorMenu extends JMenu {

    // attribute
    // 메뉴 이름과 색상을 짝지어 관리하는 열거형
    private enum EColor {
        eBlack ("검정",   Color.BLACK),
        eRed   ("빨강",   Color.RED),
        eBlue  ("파랑",   Color.BLUE),
        eOrange("주황",   Color.ORANGE);

        private final String name;
        private final Color  color;

        EColor(String name, Color color) {
            this.name  = name;
            this.color = color;
        }

        public String getName()  { return this.name; }
        public Color  getColor() { return this.color; }
    }

    // 자식
    private JMenuItem itemCustom;   // 사용자 지정 색상

    // association
    private GDrawingPanel drawingPanel;

    // constructor
    public GColorMenu() {
        super("Color");
        this.itemCustom   = null;
        this.drawingPanel = null;

        ColorActionHandler handler = new ColorActionHandler();

        // 미리 정의된 색상 메뉴 항목
        for (EColor ec : EColor.values()) {
            JMenuItem item = new JMenuItem(ec.getName());
            item.setActionCommand(ec.toString());
            item.addActionListener(handler);
            this.add(item);
        }

        this.addSeparator();

        // 사용자 지정 색상 (색상 선택 다이얼로그)
        this.itemCustom = new JMenuItem("사용자 지정");
        this.itemCustom.addActionListener(handler);
        this.add(this.itemCustom);
    }

    // setter
    public void associateWith(GDrawingPanel drawingPanel) {
        this.drawingPanel = drawingPanel;
    }

    // inner class
    private class ColorActionHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (drawingPanel == null) return;

            if (e.getSource() == itemCustom) {
                // 색상 선택 다이얼로그
                Color picked = JColorChooser.showDialog(
                        drawingPanel, "선 색상 선택", drawingPanel.getLineColor());
                if (picked != null) {
                    drawingPanel.setLineColor(picked);
                }
            } else {
                // 미리 정의된 색상
                EColor ec = EColor.valueOf(e.getActionCommand());
                drawingPanel.setLineColor(ec.getColor());
            }
        }
    }
}
