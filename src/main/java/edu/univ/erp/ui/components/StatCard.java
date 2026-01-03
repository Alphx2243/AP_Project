package edu.univ.erp.ui.components;

import edu.univ.erp.ui.Theme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class StatCard extends ModernCard {
    private final JLabel lblVal;
    private final JLabel lblTitle;

    public StatCard(String title, String value, Icon icon, Color accentColor) {
        setLayout(new BorderLayout(15, 0));
        setPreferredSize(new Dimension(200, 100));

        
        JPanel iconCircle = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 30));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        iconCircle.setOpaque(false);
        iconCircle.setPreferredSize(new Dimension(50, 50));
        iconCircle.setLayout(new GridBagLayout());
        iconCircle.add(new JLabel(icon));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        lblTitle = new JLabel(title);
        lblTitle.setFont(Theme.MAIN_FONT);
        lblTitle.setForeground(Theme.TEXT_SECONDARY);

        lblVal = new JLabel(value);
        lblVal.setFont(Theme.TITLE_FONT.deriveFont(22f));
        lblVal.setForeground(Theme.TEXT_PRIMARY);

        textPanel.add(lblTitle);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(lblVal);

        add(iconCircle, BorderLayout.WEST);
        add(textPanel, BorderLayout.CENTER);
        setBorder(new EmptyBorder(20, 20, 20, 20));
    }

    public void setValue(String val) {
        lblVal.setText(val);
    }
}
