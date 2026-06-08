package Frame;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.net.URI;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Vector;
import javax.swing.*;
import global.GConstants;
import shapes.*;
import transformer.*;

public class GDrawingPanel extends JPanel {

    // attribute
    private enum EDrawingState { eIdle, eTransforming }

    private static final int MAX_UNDO = 30;

    private EDrawingState         eDrawingState;
    private BufferedImage         bufferImage;
    private GTransformer          transformer;
    private GShape                currentShape;
    private GShape                selectedShape;
    private GShape                clipboardShape;
    private Deque<Vector<GShape>> undoStack;
    private Color                 lineColor;   // 새 도형에 적용할 선 색상

    // 자식
    private Vector<GShape> shapes;

    // association
    private GShapeToolBar toolBar;

    // constructor
    public GDrawingPanel() {
        this.eDrawingState = EDrawingState.eIdle;
        this.bufferImage   = null;
        this.transformer   = null;
        this.currentShape  = null;
        this.selectedShape = null;
        this.clipboardShape = null;
        this.undoStack     = new ArrayDeque<>();
        this.shapes        = new Vector<>();
        this.toolBar       = null;
        this.lineColor     = Color.BLACK;

        this.setBackground(Color.WHITE);
        MouseHandler mh = new MouseHandler();
        this.addMouseListener(mh);
        this.addMouseMotionListener(mh);
    }

    // setter / getter
    public Vector<GShape> getShapes()                    { return this.shapes; }
    public void associateWith(GShapeToolBar toolBar)     { this.toolBar = toolBar; }
    public Color getLineColor()                          { return this.lineColor; }
    public void  setLineColor(Color lineColor)           { this.lineColor = lineColor; }

    public void setShapes(Vector<GShape> shapes) {
        this.shapes.clear();
        this.shapes.addAll(shapes);
    }

    // methods
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (g != null && this.bufferImage != null) {
            g.drawImage(this.bufferImage, 0, 0, null);
        }
    }

    private void prepareDrawing() {
        if (getWidth() <= 0 || getHeight() <= 0) return;
        if (this.bufferImage == null
                || this.bufferImage.getWidth()  != getWidth()
                || this.bufferImage.getHeight() != getHeight()) {
            this.bufferImage = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
            clearBuffer();
        }
    }

    private void clearBuffer() {
        Graphics2D g = this.bufferImage.createGraphics();
        g.setColor(getBackground());
        g.fillRect(0, 0, getWidth(), getHeight());
        g.dispose();
    }

    private void redrawAll() {
        if (this.bufferImage == null) return;
        Graphics2D g = this.bufferImage.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(getBackground());
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(Color.BLACK);
        for (GShape shape : this.shapes) {
            shape.draw(g);
        }
        g.dispose();
        repaint();
    }

    private void startTransform(int x, int y) {
        prepareDrawing();

        if (this.toolBar.getShapeType() == GConstants.EShapeType.eSelect) {
            this.transformer = null;
            GShape.EAnchor hitAnchor = null;
            GShape         hitShape  = null;

            // (1) 이미 선택된 도형을 먼저 검사 — 앵커(eRR, eSE 등)는 selected일 때만 감지됨
            if (this.selectedShape != null) {
                hitAnchor = this.selectedShape.onShape(x, y);
                if (hitAnchor != null) {
                    hitShape = this.selectedShape;
                }
            }

            // (2) 선택된 도형에서 못 찾았으면 전체 도형을 검사 (역순: 위에 있는 도형 우선)
            if (hitShape == null) {
                for (int i = this.shapes.size() - 1; i >= 0; i--) {
                    GShape shape = this.shapes.get(i);
                    GShape.EAnchor anchor = shape.onShape(x, y);
                    if (anchor != null) {
                        hitShape  = shape;
                        hitAnchor = anchor;
                        break;
                    }
                }
            }

            // (3) 이전 선택 해제 후 새 선택 적용
            if (this.selectedShape != null && this.selectedShape != hitShape) {
                this.selectedShape.setSelected(false);
            }

            if (hitShape != null) {
                saveUndoHistory();
                this.selectedShape = hitShape;
                hitShape.setSelected(true);

                if (hitAnchor == GShape.EAnchor.eMove) {
                    this.transformer = new GMover(hitShape);
                } else if (hitAnchor == GShape.EAnchor.eRR) {
                    this.transformer = new GRotator(hitShape);
                } else {
                    this.transformer = new GScaler(hitShape, hitAnchor);
                }
                this.transformer.start(x, y);
            } else {
                // 빈 곳 클릭 — 선택 해제
                this.selectedShape = null;
            }
            redrawAll();

        } else {
            if (this.selectedShape != null) {
                this.selectedShape.setSelected(false);
                this.selectedShape = null;
            }
            saveUndoHistory();
            this.currentShape = this.toolBar.getShapeType().getShape();
            this.currentShape.setLineColor(this.lineColor);   // 현재 선 색상 적용
            this.shapes.add(this.currentShape);
            this.transformer = new GDrawer(this.currentShape);
            this.transformer.start(x, y);
        }
    }

    private void keepTransform(int x, int y) {
        if (this.transformer == null) return;
        this.transformer.keep(x, y);
        redrawAll();
    }

    private void continueDrawing(int x, int y) {
        if (this.transformer != null && this.currentShape instanceof GPolygon) {
            this.transformer.cont(x, y);
            redrawAll();
        }
    }

    private void finishTransform(int x, int y) {
        if (this.transformer != null) {
            this.transformer.finish(x, y);
            if (this.transformer instanceof GDrawer && this.currentShape instanceof GText gText) {
                String input = JOptionPane.showInputDialog(
                        this, "텍스트 입력:", "", JOptionPane.PLAIN_MESSAGE);
                if (input != null && !input.trim().isEmpty()) {
                    gText.setText(input);
                }
            }
            this.transformer  = null;
            this.currentShape = null;
        }
        redrawAll();
    }

    private void updateCursor(int x, int y) {
        for (GShape shape : this.shapes) {
            GShape.EAnchor anchor = shape.onShape(x, y);
            if (anchor == null) continue;
            switch (anchor) {
                case eMove: setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));           return;
                case eNW: case eSE: setCursor(Cursor.getPredefinedCursor(Cursor.NW_RESIZE_CURSOR)); return;
                case eNE: case eSW: setCursor(Cursor.getPredefinedCursor(Cursor.NE_RESIZE_CURSOR)); return;
                case eN:  case eS:  setCursor(Cursor.getPredefinedCursor(Cursor.N_RESIZE_CURSOR));  return;
                case eW:  case eE:  setCursor(Cursor.getPredefinedCursor(Cursor.W_RESIZE_CURSOR));  return;
                case eRR: setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));             return;
                default: break;
            }
        }
        setCursor(Cursor.getDefaultCursor());
    }

    // Undo / Edit
    public void saveUndoHistory() {
        Vector<GShape> snapshot = new Vector<>();
        for (GShape shape : this.shapes) {
            snapshot.add(shape.clone());
        }
        this.undoStack.push(snapshot);
        if (this.undoStack.size() > MAX_UNDO) {
            ((ArrayDeque<Vector<GShape>>) this.undoStack).removeLast();
        }
    }

    public void undo() {
        if (!this.undoStack.isEmpty()) {
            if (this.selectedShape != null) {
                this.selectedShape.setSelected(false);
                this.selectedShape = null;
            }
            Vector<GShape> snapshot = this.undoStack.pop();
            this.shapes.clear();
            this.shapes.addAll(snapshot);
            redrawAll();
        }
    }

    public void deleteSelectedShape() {
        if (this.selectedShape != null) {
            saveUndoHistory();
            this.selectedShape.setSelected(false);
            this.shapes.remove(this.selectedShape);
            this.selectedShape = null;
            redrawAll();
        }
    }

    public void copyShape() {
        if (this.selectedShape != null) {
            this.clipboardShape = this.selectedShape.clone();
        }
    }

    public void pasteShape() {
        if (this.clipboardShape != null) {
            saveUndoHistory();
            GShape newShape = this.clipboardShape.clone();
            // affineTransform에 translate(15,15) 누적 — 로컬 좌표 불변
            newShape.move(15, 15);

            if (this.selectedShape != null) {
                this.selectedShape.setSelected(false);
            }
            this.selectedShape  = newShape;
            newShape.setSelected(true);
            this.shapes.add(newShape);
            this.clipboardShape = newShape.clone();
            redrawAll();
        }
    }

    public void clearCanvas() {
        this.shapes.clear();
        this.selectedShape  = null;
        this.currentShape   = null;
        clearBuffer();
        repaint();
    }

    // inner class: MouseHandler
    private class MouseHandler implements MouseListener, MouseMotionListener {

        @Override
        public void mouseClicked(MouseEvent e) {
            if (e.getButton() != MouseEvent.BUTTON1) return;

            if (toolBar.getShapeType() == GConstants.EShapeType.eSelect
                    && e.getClickCount() == 2) {
                for (GShape shape : shapes) {
                    if (shape.onShape(e.getX(), e.getY()) != null
                            && shape instanceof GText gText) {
                        if (gText.isLink()) {
                            try {
                                if (Desktop.isDesktopSupported()) {
                                    Desktop.getDesktop().browse(new URI(gText.getText().trim()));
                                }
                            } catch (Exception ex) {
                                System.err.println("브라우저 오류: " + ex.getMessage());
                            }
                        } else {
                            saveUndoHistory();
                            String input = JOptionPane.showInputDialog(
                                    GDrawingPanel.this, "텍스트 수정:", gText.getText());
                            if (input != null) {
                                gText.setText(input);
                                redrawAll();
                            }
                        }
                        return;
                    }
                }
            }

            if (toolBar.getShapeType().getDrawingType() != GConstants.EDrawingType.eNPoint) return;

            if (e.getClickCount() == 1) {
                if (eDrawingState == EDrawingState.eIdle) {
                    startTransform(e.getX(), e.getY());
                    eDrawingState = EDrawingState.eTransforming;
                } else {
                    continueDrawing(e.getX(), e.getY());
                }
            } else if (e.getClickCount() == 2) {
                if (eDrawingState == EDrawingState.eTransforming) {
                    finishTransform(e.getX(), e.getY());
                    eDrawingState = EDrawingState.eIdle;
                }
            }
        }

        @Override
        public void mousePressed(MouseEvent e) {
            if (toolBar.getShapeType().getDrawingType() == GConstants.EDrawingType.e2Point) {
                if (eDrawingState == EDrawingState.eIdle) {
                    startTransform(e.getX(), e.getY());
                    // 선택 모드에서 빈 곳을 누르면 transformer가 null이므로
                    // 상태를 eIdle로 유지하여 다음 클릭이 정상 처리되도록 한다.
                    if (transformer != null) {
                        eDrawingState = EDrawingState.eTransforming;
                    }
                }
            }
        }

        @Override
        public void mouseDragged(MouseEvent e) {
            if (toolBar.getShapeType().getDrawingType() == GConstants.EDrawingType.e2Point) {
                if (eDrawingState == EDrawingState.eTransforming) {
                    keepTransform(e.getX(), e.getY());
                }
            }
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            if (toolBar.getShapeType().getDrawingType() == GConstants.EDrawingType.e2Point) {
                if (eDrawingState == EDrawingState.eTransforming) {
                    finishTransform(e.getX(), e.getY());
                    eDrawingState = EDrawingState.eIdle;
                }
            }
        }

        @Override
        public void mouseMoved(MouseEvent e) {
            if (toolBar.getShapeType().getDrawingType() == GConstants.EDrawingType.eNPoint
                    && eDrawingState == EDrawingState.eTransforming) {
                keepTransform(e.getX(), e.getY());
            }
            if (toolBar.getShapeType() == GConstants.EShapeType.eSelect) {
                updateCursor(e.getX(), e.getY());
            }
        }

        @Override public void mouseEntered(MouseEvent e) {}
        @Override public void mouseExited(MouseEvent e)  {}
    }
}
