package edu.univ.erp.ui.components;

import edu.univ.erp.ui.Theme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ModernDialog {

    public static void showInfo(Component parent, String title, String message) {
        show(parent, title, message, Theme.PRIMARY);
    }

    public static void showError(Component parent, String title, String message) {
        show(parent, title, message, Theme.DANGER);
    }

    private static void show(Component parent, String title, String message, Color accent) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(parent), title,
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setBackground(new Color(0, 0, 0, 0));

        ModernCard card = new ModernCard();
        card.setLayout(new BorderLayout(0, 20));
        card.setBorder(new EmptyBorder(30, 35, 30, 35));
        card.setPreferredSize(new Dimension(400, 220));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(Theme.TITLE_FONT.deriveFont(18f));
        titleLbl.setForeground(accent);
        card.add(titleLbl, BorderLayout.NORTH);

        JTextArea msgArea = new JTextArea(message);
        msgArea.setFont(Theme.MAIN_FONT);
        msgArea.setForeground(Theme.TEXT_PRIMARY);
        msgArea.setOpaque(false);
        msgArea.setEditable(false);
        msgArea.setLineWrap(true);
        msgArea.setWrapStyleWord(true);
        card.add(msgArea, BorderLayout.CENTER);

        ModernButton btnOk = new ModernButton("Dismiss", true);
        btnOk.addActionListener(e -> dialog.dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(btnOk);
        card.add(btnPanel, BorderLayout.SOUTH);

        dialog.setContentPane(card);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    public static boolean showConfirm(Component parent, String title, String message) {
        final boolean[] result = { false };
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(parent), title,
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setBackground(new Color(0, 0, 0, 0));

        ModernCard card = new ModernCard();
        card.setLayout(new BorderLayout(0, 20));
        card.setBorder(new EmptyBorder(30, 35, 30, 35));
        card.setPreferredSize(new Dimension(420, 240));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(Theme.TITLE_FONT.deriveFont(18f));
        titleLbl.setForeground(Theme.PRIMARY);
        card.add(titleLbl, BorderLayout.NORTH);

        JTextArea msgArea = new JTextArea(message);
        msgArea.setFont(Theme.MAIN_FONT);
        msgArea.setForeground(Theme.TEXT_PRIMARY);
        msgArea.setOpaque(false);
        msgArea.setEditable(false);
        msgArea.setLineWrap(true);
        msgArea.setWrapStyleWord(true);
        card.add(msgArea, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        btnPanel.setOpaque(false);

        ModernButton btnCancel = new ModernButton("Cancel", false);
        btnCancel.addActionListener(e -> dialog.dispose());

        ModernButton btnConfirm = new ModernButton("Confirm", true);
        btnConfirm.addActionListener(e -> {
            result[0] = true;
            dialog.dispose();
        });

        btnPanel.add(btnCancel);
        btnPanel.add(btnConfirm);
        card.add(btnPanel, BorderLayout.SOUTH);

        dialog.setContentPane(card);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return result[0];
    }
}
