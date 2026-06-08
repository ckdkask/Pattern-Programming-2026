package Frame;

import javax.swing.JMenuBar;

import menus.GColorMenu;
import menus.GEditMenu;
import menus.GFileMenu;

public class GMenuBar extends JMenuBar {

    // 자식 컴포넌트
    private GFileMenu fileMenu;
    private GEditMenu editMenu;
    private GColorMenu colorMenu;

    // constructor
    public GMenuBar() {
        this.fileMenu = null;
        this.editMenu = null;
        this.colorMenu = null;

        this.fileMenu = new GFileMenu();
        this.add(this.fileMenu);

        this.editMenu = new GEditMenu();
        this.add(this.editMenu);

        this.colorMenu = new GColorMenu();
        this.add(this.colorMenu);
    }

    // getter
    public GFileMenu getFileMenu() { return this.fileMenu; }
    public GEditMenu getEditMenu() { return this.editMenu; }
    public GColorMenu getColorMenu() { return this.colorMenu; }
}
