package edu.univ.erp.ui.components;

import edu.univ.erp.ui.Theme;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ModernButton extends JButton {
    private boolean isPrimary;
    private Color normalColor;
    private Color hoverColor;

    
    public ModernButton(String text, boolean isPrimary) {
        this(text, isPrimary, null);
    }

    
    public ModernButton(String text, boolean isPrimary, Icon icon) {
        super(text);
        this.isPrimary = isPrimary;
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setFont(Theme.MAIN_FONT.deriveFont(Font.BOLD));
        if (icon != null) {
            setIcon(icon);
        }

        if (isPrimary) {
            normalColor = Theme.PRIMARY;
            hoverColor = Theme.PRIMARY_HOVER;
            setForeground(Theme.TEXT_ON_PRIMARY);
        } else {
            normalColor = Theme.SECONDARY;
            hoverColor = Theme.BORDER;
            setForeground(Theme.TEXT_PRIMARY);
        }

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(hoverColor);
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBackground(normalColor);
                repaint();
            }
        });

        setBackground(normalColor);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (!isPrimary) {
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
        }

        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

        g2.dispose();
        super.paintComponent(g);
    }
}
