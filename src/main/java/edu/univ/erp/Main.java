package edu.univ.erp;

import com.formdev.flatlaf.FlatDarkLaf;
import edu.univ.erp.ui.Theme;
import edu.univ.erp.ui.LoginFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
            Theme.setupUIManager(); 
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("CheckBox.arc", 4);
            UIManager.put("Component.focusWidth", 1);
            UIManager.put("ScrollBar.showButtons", true);
            UIManager.put("ScrollBar.width", 12);
            UIManager.put("DefaultFont", Theme.MAIN_FONT);
        } catch (Exception e) {
        }
        SwingUtilities.invokeLater(() -> {
            LoginFrame lf = new LoginFrame();
            lf.setVisible(true);
        });
    }
}
