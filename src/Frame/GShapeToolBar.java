package Frame;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import global.GConstants;

public class GShapeToolBar extends JToolBar {

    // attribute
    private GConstants.EShapeType eShapeType;

    // constructor
    public GShapeToolBar() {
        this.eShapeType = GConstants.EShapeType.eSelect;

        ActionHandler actionHandler = new ActionHandler();
        ButtonGroup   group         = new ButtonGroup();

        for (GConstants.EShapeType type : GConstants.EShapeType.values()) {
            JRadioButton btn = new JRadioButton(type.getName());
            btn.setActionCommand(type.toString());
            btn.addActionListener(actionHandler);
            group.add(btn);
            this.add(btn);
        }
        ((JRadioButton) this.getComponentAtIndex(
            GConstants.EShapeType.eSelect.ordinal())).doClick();
    }

    // getter
    public GConstants.EShapeType getShapeType() { return this.eShapeType; }

    // inner class
    private class ActionHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            eShapeType = GConstants.EShapeType.valueOf(e.getActionCommand());
        }
    }
}
