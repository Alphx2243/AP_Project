package edu.univ.erp.ui.components;

import edu.univ.erp.ui.Theme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class Sidebar extends JPanel {
    private final List<SidebarItem> items = new ArrayList<>();
    private SidebarItem activeItem;
    private final Consumer<String> onNavigation;
    private final JPanel itemsPanel;

    public Sidebar(Consumer<String> onNavigation) {
        this.onNavigation = onNavigation;
        setLayout(new BorderLayout());
        setBackground(Theme.SIDEBAR_BG);
        setPreferredSize(new Dimension(240, 0));
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER));

        
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 30));
        header.setOpaque(false);
        JLabel logo = new JLabel("IIITD Portal");
        logo.setFont(Theme.TITLE_FONT.deriveFont(20f));
        logo.setForeground(Theme.PRIMARY);
        header.add(logo);
        add(header, BorderLayout.NORTH);

        
        itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setOpaque(false);
        itemsPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        add(itemsPanel, BorderLayout.CENTER);
    }

    public void addItem(String label, Icon icon, String key) {
        SidebarItem item = new SidebarItem(label, icon, key);
        items.add(item);
        itemsPanel.add(item);
        itemsPanel.add(Box.createVerticalStrut(8));

        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                setActive(item);
                onNavigation.accept(key);
            }
        });

        if (activeItem == null) {
            setActive(item);
        }
    }

    private void setActive(SidebarItem item) {
        if (activeItem != null) {
            activeItem.setActive(false);
        }
        activeItem = item;
        activeItem.setActive(true);
        repaint();
    }

    private class SidebarItem extends JPanel {
        private boolean isActive = false;
        private boolean isHovered = false;
        private final JLabel labelComponent;

        public SidebarItem(String label, Icon icon, String key) {
            setLayout(new FlowLayout(FlowLayout.LEFT, 15, 12));
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

            JLabel iconLabel = new JLabel(icon);
            labelComponent = new JLabel(label);
            labelComponent.setFont(Theme.MAIN_FONT.deriveFont(Font.BOLD));
            labelComponent.setForeground(Theme.TEXT_SECONDARY);

            add(iconLabel);
            add(labelComponent);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }
            });
        }

        public void setActive(boolean active) {
            this.isActive = active;
            labelComponent.setForeground(active ? Theme.PRIMARY : Theme.TEXT_SECONDARY);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (isActive || isHovered) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (isActive) {
                    g2.setColor(
                            new Color(Theme.PRIMARY.getRed(), Theme.PRIMARY.getGreen(), Theme.PRIMARY.getBlue(), 30));
                } else {
                    g2.setColor(new Color(255, 255, 255, 10));
                }

                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                if (isActive) {
                    g2.setColor(Theme.PRIMARY);
                    g2.fillRect(0, 10, 4, getHeight() - 20);
                }
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
