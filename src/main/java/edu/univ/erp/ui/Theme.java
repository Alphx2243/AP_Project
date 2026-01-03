package edu.univ.erp.ui;

import java.awt.Color;
import java.awt.Font;

public class Theme {
    
    public static final Color PRIMARY = new Color(0x06B6D4); 
    public static final Color PRIMARY_HOVER = new Color(0x3B82F6); 
    public static final Color SECONDARY = new Color(0x1E293B); 
    public static final Color ACCENT = new Color(0x00C4B4); 

    
    public static final Color SUCCESS = new Color(0x10B981);
    public static final Color DANGER = new Color(0xEF4444);
    public static final Color WARNING = new Color(0xF59E0B);

    
    public static final Color BG_MAIN = new Color(0x09090B);
    public static final Color BG_CARD = new Color(0x111114); 
    public static final Color SIDEBAR_BG = new Color(0x0C0C0E);
    public static final Color BORDER = new Color(0x27272A);
    public static final Color GLASS_BORDER = new Color(255, 255, 255, 15);
    public static final Color CARD_HOVER = new Color(0x1A1A1E);

    
    public static final Color TEXT_PRIMARY = new Color(0xFAFAFA);
    public static final Color TEXT_SECONDARY = new Color(0xA1A1AA);
    public static final Color TEXT_ON_PRIMARY = Color.WHITE;

    
    public static final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.BOLD, 15);

    public static void setupUIManager() {
        try {
            
            javax.swing.UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatDarkLaf());

            
            javax.swing.UIManager.put("Component.arc", 12);
            javax.swing.UIManager.put("Button.arc", 12);
            javax.swing.UIManager.put("TextComponent.arc", 12);
            javax.swing.UIManager.put("ScrollBar.thumbArc", 999);

            
            javax.swing.UIManager.put("OptionPane.background", BG_MAIN);
            javax.swing.UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
            javax.swing.UIManager.put("Panel.background", BG_MAIN);
            javax.swing.UIManager.put("Label.foreground", TEXT_PRIMARY);

            
            javax.swing.UIManager.put("Button.background", SECONDARY);
            javax.swing.UIManager.put("Button.foreground", TEXT_PRIMARY);
            javax.swing.UIManager.put("Button.font", MAIN_FONT);

            
            javax.swing.UIManager.put("TextField.background", BG_CARD);
            javax.swing.UIManager.put("TextField.foreground", TEXT_PRIMARY);
            javax.swing.UIManager.put("TextField.caretForeground", PRIMARY);
            javax.swing.UIManager.put("PasswordField.background", BG_CARD);
            javax.swing.UIManager.put("PasswordField.foreground", TEXT_PRIMARY);
            javax.swing.UIManager.put("ComboBox.background", BG_CARD);
            javax.swing.UIManager.put("ComboBox.foreground", TEXT_PRIMARY);

            
            javax.swing.UIManager.put("ScrollBar.width", 10);
            javax.swing.UIManager.put("ScrollBar.showButtons", false);

        } catch (Exception e) {
        }
    }
}
