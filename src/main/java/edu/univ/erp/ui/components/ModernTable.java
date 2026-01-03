package edu.univ.erp.ui.components;

import edu.univ.erp.ui.Theme;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class ModernTable extends JTable {
    public ModernTable() {
        setRowHeight(40);
        setFont(Theme.MAIN_FONT);
        setGridColor(new Color(255, 255, 255, 10));
        setSelectionBackground(
                new Color(Theme.PRIMARY.getRed(), Theme.PRIMARY.getGreen(), Theme.PRIMARY.getBlue(), 40));
        setSelectionForeground(Theme.PRIMARY);
        setShowVerticalLines(false);
        setIntercellSpacing(new Dimension(0, 0));
        setBackground(Theme.BG_CARD);
        setForeground(Theme.TEXT_PRIMARY);
        setFocusable(false);
        setBorder(null);

        
        JTableHeader header = getTableHeader();
        header.setFont(Theme.MAIN_FONT.deriveFont(Font.BOLD));
        header.setBackground(Theme.SIDEBAR_BG);
        header.setForeground(Theme.TEXT_SECONDARY);
        header.setPreferredSize(new Dimension(100, 45));
        header.setBorder(BorderFactory.createEmptyBorder());

        
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (c instanceof JLabel) {
                    JLabel lbl = (JLabel) c;
                    lbl.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
                }

                if (isSelected) {
                    c.setBackground(
                            new Color(Theme.PRIMARY.getRed(), Theme.PRIMARY.getGreen(), Theme.PRIMARY.getBlue(), 40));
                    c.setForeground(Theme.PRIMARY);
                } else {
                    c.setBackground(row % 2 == 0 ? Theme.BG_CARD : Theme.BG_MAIN);
                    c.setForeground(Theme.TEXT_PRIMARY);
                }
                return c;
            }
        };
        setDefaultRenderer(Object.class, renderer);
    }
}
