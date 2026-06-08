package menus;

import java.awt.Toolkit;
import java.awt.event.*;
import javax.swing.*;
import Frame.GDrawingPanel;

public class GEditMenu extends JMenu {

    // 자식
    private JMenuItem itemUndo, itemDelete, itemCopy, itemPaste;

    // association
    private GDrawingPanel drawingPanel;

    // constructor
    public GEditMenu() {
        super("Edit");
        this.drawingPanel = null;

        EditActionHandler handler      = new EditActionHandler();
        int               shortcutMask = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();

        this.itemUndo   = new JMenuItem("Undo");
        this.itemDelete = new JMenuItem("Delete");
        this.itemCopy   = new JMenuItem("Copy");
        this.itemPaste  = new JMenuItem("Paste");

        this.itemUndo  .setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, shortcutMask));
        this.itemDelete.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0));
        this.itemCopy  .setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, shortcutMask));
        this.itemPaste .setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, shortcutMask));

        for (JMenuItem item : new JMenuItem[]{ itemUndo, itemDelete, itemCopy, itemPaste }) {
            item.addActionListener(handler);
        }

        this.add(this.itemUndo);
        this.addSeparator();
        this.add(this.itemDelete);
        this.addSeparator();
        this.add(this.itemCopy);
        this.add(this.itemPaste);
    }

    // setter
    public void associateWith(GDrawingPanel drawingPanel) {
        this.drawingPanel = drawingPanel;
    }

    // inner class
    private class EditActionHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (drawingPanel == null) return;
            Object src = e.getSource();
            if      (src == itemUndo)   drawingPanel.undo();
            else if (src == itemDelete) drawingPanel.deleteSelectedShape();
            else if (src == itemCopy)   drawingPanel.copyShape();
            else if (src == itemPaste)  drawingPanel.pasteShape();
        }
    }
}
