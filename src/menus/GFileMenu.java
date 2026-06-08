package menus;

import java.awt.Toolkit;
import java.awt.event.*;
import java.io.*;
import java.util.Vector;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import Frame.GDrawingPanel;
import shapes.GShape;

public class GFileMenu extends JMenu {

    // attribute
    private File currentFile;

    // 자식
    private JMenuItem itemNew, itemOpen, itemSave, itemSaveAs, itemPrint, itemQuit;

    // association
    private GDrawingPanel drawingPanel;

    // constructor
    public GFileMenu() {
        super("File");
        this.currentFile  = null;
        this.drawingPanel = null;

        FileActionHandler handler      = new FileActionHandler();
        int               shortcutMask = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();

        this.itemNew    = new JMenuItem("New");
        this.itemOpen   = new JMenuItem("Open");
        this.itemSave   = new JMenuItem("Save");
        this.itemSaveAs = new JMenuItem("Save As..");
        this.itemPrint  = new JMenuItem("Print");
        this.itemQuit   = new JMenuItem("Quit");

        this.itemNew   .setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, shortcutMask));
        this.itemOpen  .setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, shortcutMask));
        this.itemSave  .setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, shortcutMask));
        this.itemSaveAs.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S,
            shortcutMask | ActionEvent.SHIFT_MASK));
        this.itemPrint .setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P, shortcutMask));
        this.itemQuit  .setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, shortcutMask));

        for (JMenuItem item : new JMenuItem[]{ itemNew, itemOpen, itemSave,
                                               itemSaveAs, itemPrint, itemQuit }) {
            item.addActionListener(handler);
        }

        this.add(this.itemNew);
        this.addSeparator();
        this.add(this.itemOpen);
        this.add(this.itemSave);
        this.add(this.itemSaveAs);
        this.addSeparator();
        this.add(this.itemPrint);
        this.addSeparator();
        this.add(this.itemQuit);
    }

    // setter
    public void associateWith(GDrawingPanel drawingPanel) {
        this.drawingPanel = drawingPanel;
    }

    // methods
    private void newFile() {
        int reply = JOptionPane.showConfirmDialog(
            this.drawingPanel, "새 캔버스를 여시겠습니까?", "New", JOptionPane.YES_NO_OPTION);
        if (reply == JOptionPane.YES_OPTION) {
            this.drawingPanel.clearCanvas();
            this.currentFile = null;
        }
    }

    @SuppressWarnings("unchecked")
    private void openFile() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("그림판 파일 (*.vvd)", "vvd"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                Vector<GShape> loaded = (Vector<GShape>) ois.readObject();
                this.drawingPanel.setShapes(loaded);
                this.drawingPanel.repaint();
                this.currentFile = file;
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "파일 로드 오류: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void saveFile() {
        if (this.currentFile != null) {
            saveData(this.currentFile);
        } else {
            saveAsFile();
        }
    }

    private void saveAsFile() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("그림판 파일 (*.vvd)", "vvd"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            if (!file.getName().endsWith(".vvd")) {
                file = new File(file.getAbsolutePath() + ".vvd");
            }
            saveData(file);
            this.currentFile = file;
        }
    }

    private void saveData(File file) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(this.drawingPanel.getShapes());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "저장 오류: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void printFile() {
        javax.swing.RepaintManager rm =
            javax.swing.RepaintManager.currentManager(this.drawingPanel);
        rm.setDoubleBufferingEnabled(false);
        java.awt.print.PrinterJob job = java.awt.print.PrinterJob.getPrinterJob();
        job.setPrintable((graphics, pageFormat, pageIndex) -> {
            if (pageIndex > 0) return java.awt.print.Printable.NO_SUCH_PAGE;
            drawingPanel.paint(graphics);
            return java.awt.print.Printable.PAGE_EXISTS;
        });
        if (job.printDialog()) {
            try { job.print(); }
            catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "인쇄 오류: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } finally {
                rm.setDoubleBufferingEnabled(true);
            }
        }
    }

    private void quitApplication() {
        int reply = JOptionPane.showConfirmDialog(
            this.drawingPanel, "종료하시겠습니까?", "Quit", JOptionPane.YES_NO_OPTION);
        if (reply == JOptionPane.YES_OPTION) System.exit(0);
    }

    // inner class
    private class FileActionHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Object src = e.getSource();
            if      (src == itemNew)    newFile();
            else if (src == itemOpen)   openFile();
            else if (src == itemSave)   saveFile();
            else if (src == itemSaveAs) saveAsFile();
            else if (src == itemPrint)  printFile();
            else if (src == itemQuit)   quitApplication();
        }
    }
}
