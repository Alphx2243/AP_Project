package edu.univ.erp.ui;

import edu.univ.erp.auth.AuthService;
import edu.univ.erp.auth.Session;
import edu.univ.erp.dao.SettingsDAO;
import edu.univ.erp.domain.AuthUser;
import javax.swing.*;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.net.URL;

public class LoginFrame extends JFrame {
    private final SettingsDAO settingsDAO = new SettingsDAO();
    private final JTextField username = new JTextField(20);
    private final JPasswordField password = new JPasswordField(20);
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        setTitle("ERP Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 220);
        setLocationRelativeTo(null);
        init();
    }

    private void init() {
        Color bg = Theme.BG_MAIN;
        Color textSecondary = Theme.TEXT_SECONDARY;

        JPanel mainContent = new JPanel(new GridBagLayout());
        mainContent.setBackground(bg);

        edu.univ.erp.ui.components.ModernCard card = new edu.univ.erp.ui.components.ModernCard();
        card.setPreferredSize(new Dimension(360, 320));
        card.setLayout(new BorderLayout(0, 20));

        
        JPanel cardHeader = new JPanel(new BorderLayout(10, 5));
        cardHeader.setOpaque(false);

        JLabel logoLabel = new JLabel();
        URL logoUrl = getClass().getResource("/Logo.png");
        if (logoUrl != null) {
            ImageIcon rawIcon = new ImageIcon(logoUrl);
            Image scaled = rawIcon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(scaled));
        }

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 2));
        titlePanel.setOpaque(false);
        JLabel title = new JLabel("IIIT-Delhi ERP");
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Theme.PRIMARY);
        JLabel subtitle = new JLabel("Sign in to your account");
        subtitle.setFont(Theme.MAIN_FONT);
        subtitle.setForeground(textSecondary);
        titlePanel.add(title);
        titlePanel.add(subtitle);

        JPanel headerContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        headerContainer.setOpaque(false);
        if (logoUrl != null)
            headerContainer.add(logoLabel);
        headerContainer.add(titlePanel);

        cardHeader.add(headerContainer, BorderLayout.CENTER);

        
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 0, 2, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridy = 0;
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(Theme.MAIN_FONT.deriveFont(Font.BOLD));
        userLabel.setForeground(Theme.TEXT_PRIMARY);
        form.add(userLabel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        username.setPreferredSize(new Dimension(0, 35));
        username.setBackground(Theme.BG_CARD);
        username.setForeground(Theme.TEXT_PRIMARY);
        username.setCaretColor(Theme.PRIMARY);
        username.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        form.add(username, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 2, 0);
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(Theme.MAIN_FONT.deriveFont(Font.BOLD));
        passLabel.setForeground(Theme.TEXT_PRIMARY);
        form.add(passLabel, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 20, 0);
        password.setPreferredSize(new Dimension(0, 35));
        password.setBackground(Theme.BG_CARD);
        password.setForeground(Theme.TEXT_PRIMARY);
        password.setCaretColor(Theme.PRIMARY);
        password.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        form.add(password, gbc);

        edu.univ.erp.ui.components.ModernButton loginBtn = new edu.univ.erp.ui.components.ModernButton("Login", true);
        loginBtn.setPreferredSize(new Dimension(0, 40));
        gbc.gridy = 4;
        gbc.insets = new Insets(10, 0, 5, 0);
        form.add(loginBtn, gbc);

        card.add(cardHeader, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);

        JLabel hint = new JLabel("Use institute credentials", SwingConstants.CENTER);
        hint.setForeground(textSecondary);
        hint.setFont(Theme.MAIN_FONT.deriveFont(11f));
        card.add(hint, BorderLayout.SOUTH);

        mainContent.add(card);

        loginBtn.addActionListener(e -> onLogin(e));
        getRootPane().setDefaultButton(loginBtn);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(mainContent, BorderLayout.CENTER);

        setSize(450, 450);
        setLocationRelativeTo(null);
    }

    private void onLogin(ActionEvent ev) {
        String u = username.getText().trim();
        String p = new String(password.getPassword()).trim();
        if ((u.isEmpty()) || (p.isEmpty())) {
            edu.univ.erp.ui.components.ModernDialog.showError(this, "Login Error", "Fields cannot be empty.");
            return;
        }
        try {
            AuthUser au = authService.login(u, p);

            boolean maintenanceOn = settingsDAO.isMaintenanceOn();
            if ((maintenanceOn) && (!au.isAdmin())) {
                edu.univ.erp.ui.components.ModernDialog.showInfo(this, "Maintenance",
                        "System is currently under maintenance\n" + "Making changes not allowed");
            }

            Session.setCurrent(au);
            SwingUtilities.invokeLater(() -> {
                dispose();
                if (au.isAdmin()) {
                    new AdminDashboard().setVisible(true);
                } else if (au.isInstructor()) {
                    new InstructorDashboard().setVisible(true);
                } else {
                    new StudentDashboard().setVisible(true);
                }
            });
        } catch (Exception e) {
            edu.univ.erp.ui.components.ModernDialog.showError(this, "Login Failed", e.getMessage());
        }
    }

}
