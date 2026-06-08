package Frame;

import java.awt.BorderLayout;
import javax.swing.JFrame;

public class GMainFrame extends JFrame {

    // 자식
    private GMenuBar      menuBar;
    private GShapeToolBar toolBar;
    private GDrawingPanel drawingPanel;

    // constructor
    public GMainFrame() {
        this.menuBar      = null;
        this.toolBar      = null;
        this.drawingPanel = null;

        this.setTitle("Graphics Editor");
        this.setLocation(200, 200);
        this.setSize(800, 600);
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        this.setLayout(new BorderLayout());

        this.menuBar = new GMenuBar();
        this.setJMenuBar(this.menuBar);

        this.toolBar = new GShapeToolBar();
        this.add(this.toolBar, BorderLayout.NORTH);

        this.drawingPanel = new GDrawingPanel();
        this.add(this.drawingPanel, BorderLayout.CENTER);

        // association 연결
        this.menuBar.getFileMenu().associateWith(this.drawingPanel);
        this.menuBar.getEditMenu().associateWith(this.drawingPanel);
        this.menuBar.getColorMenu().associateWith(this.drawingPanel);
        this.drawingPanel.associateWith(this.toolBar);
    }
}
