package edu.univ.erp.ui;

import edu.univ.erp.auth.Session;
import edu.univ.erp.domain.*;
import edu.univ.erp.dao.*;
import edu.univ.erp.service.InstructorService;
import edu.univ.erp.ui.components.Sidebar;
import edu.univ.erp.ui.components.StatCard;
import edu.univ.erp.ui.components.ModernButton;
import edu.univ.erp.ui.components.ModernDialog;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import javax.swing.border.EmptyBorder;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InstructorDashboard extends JFrame {

    private final EnrollmentDAO enrDao = new EnrollmentDAO();
    private final InstructorService svc = new InstructorService();
    private final CourseDAO courseDAO = new CourseDAO();

    private final DefaultTableModel secModel = new DefaultTableModel(
            new Object[] { "SectionID", "Course", "Room", "Students", "Class Avg" }, 0);
    private final DefaultTableModel stuModel = new DefaultTableModel(
            new Object[] { "EnrollmentID", "Roll No", "Student Name", "Attendance", "Final Grade" }, 0);

    private JPanel contentCards;
    private CardLayout cardLayout;
    private StatCard statSecs, statStus, statPass, statAtt;
    private int currentSectionId = -1;
    private edu.univ.erp.ui.components.ModernTable tblSecRef;
    private edu.univ.erp.ui.components.ModernTable tblStuRef;
    private JTextField searchField;

    public InstructorDashboard() {
        setTitle("Instructor Portal - IIIT Delhi");
        setSize(1280, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        boolean maintain_flag = new SettingsDAO().isMaintenanceOn();
        init(maintain_flag);
    }

    private void init(boolean maintain_flag) {
        AuthUser u = Session.getCurrent();
        if (u == null) {
            dispose();
            new LoginFrame().setVisible(true);
            return;
        }

        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(Theme.BG_MAIN);

        cardLayout = new CardLayout();
        contentCards = new JPanel(cardLayout);
        contentCards.setOpaque(false);

        Sidebar sidebar = new Sidebar(key -> cardLayout.show(contentCards, key));
        sidebar.addItem("Overview", safeIcon("/icons/dashboard.png", 20), "OVERVIEW");
        sidebar.addItem("Roster", safeIcon("/icons/users.png", 20), "ROSTER");
        sidebar.addItem("Grading", safeIcon("/icons/management.png", 20), "GRADING");

        contentCards.add(instructorOverview(), "OVERVIEW");
        contentCards.add(instructorRoster(maintain_flag), "ROSTER");
        contentCards.add(instructorGrading(maintain_flag), "GRADING");

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(15, 25, 15, 25));

        JLabel welcome = new JLabel("Welcome, Prof. " + u.getUsername());
        welcome.setFont(Theme.TITLE_FONT.deriveFont(18f));
        welcome.setForeground(Theme.TEXT_PRIMARY);
        header.add(welcome, BorderLayout.WEST);

        ModernButton btnLogout = new ModernButton("Logout", false, safeIcon("/icons/logout.png", 18));
        btnLogout.addActionListener(e -> {
            Session.clear();
            dispose();
            new LoginFrame().setVisible(true);
        });
        header.add(btnLogout, BorderLayout.EAST);

        mainContainer.add(sidebar, BorderLayout.WEST);

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setOpaque(false);
        centerWrapper.add(header, BorderLayout.NORTH);
        centerWrapper.add(contentCards, BorderLayout.CENTER);

        mainContainer.add(centerWrapper, BorderLayout.CENTER);
        setContentPane(mainContainer);

        loadInitialData(u.getUserId());
    }

    private void loadInitialData(int userId) {
        new Thread(() -> {
            try {
                Map<String, Object> stats = svc.getInstructorStats(userId);
                List<Section> sections = svc.getSectionsForInstructor(userId);

                SwingUtilities.invokeLater(() -> {
                    secModel.setRowCount(0);
                    for (Section s : sections) {
                        Course c = courseDAO.findById(s.getCourseId());
                        int count = enrDao.listBySection(s.getSectionId()).size();
                        double avg = svc.getClassAverage(s.getSectionId());
                        secModel.addRow(new Object[] { s.getSectionId(), (c != null ? c.getCode() : s.getCourseId()),
                                s.getRoom(), count, String.format("%.1f", avg) });
                    }

                    if (statSecs != null)
                        statSecs.setValue(String.valueOf(((Double) stats.getOrDefault("sections", 0.0)).intValue()));
                    if (statStus != null)
                        statStus.setValue(String.valueOf(((Double) stats.getOrDefault("students", 0.0)).intValue()));
                    if (statAtt != null)
                        statAtt.setValue(String.format("%.1f%%", stats.getOrDefault("avgAttendance", 0.0)));
                    if (statPass != null)
                        statPass.setValue(String.format("%.1f%%", stats.getOrDefault("passRate", 0.0)));
                });
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }

    private JPanel instructorOverview() {
        JPanel p = new JPanel(new BorderLayout(20, 20));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel stats = new JPanel(new GridLayout(1, 4, 20, 0));
        stats.setOpaque(false);
        statSecs = new StatCard("Active Sections", "...", safeIcon("/icons/academic.png", 24), Theme.PRIMARY);
        statStus = new StatCard("Total Students", "...", safeIcon("/icons/users.png", 24), Theme.SUCCESS);
        statAtt = new StatCard("Avg Attendance", "...", safeIcon("/icons/management.png", 24), Theme.WARNING);
        statPass = new StatCard("Pass Rate", "...", safeIcon("/icons/academic.png", 24), Theme.SUCCESS);

        stats.add(statSecs);
        stats.add(statStus);
        stats.add(statAtt);
        stats.add(statPass);

        p.add(stats, BorderLayout.NORTH);

        edu.univ.erp.ui.components.ModernCard info = new edu.univ.erp.ui.components.ModernCard();
        info.setLayout(new BorderLayout());
        JLabel txt = new JLabel(
                "<html><body style='padding:20px'><h3>Instructor Overview</h3><p>Manage your sections and grades efficiently using the roster and grading tools.</p></body></html>");
        txt.setForeground(Theme.TEXT_PRIMARY);
        info.add(txt, BorderLayout.CENTER);
        p.add(info, BorderLayout.CENTER);

        return p;
    }

    private JPanel instructorRoster(boolean maintain_flag) {
        JPanel p = new JPanel(new BorderLayout(20, 20));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchBar.setOpaque(false);
        JLabel searchLbl = new JLabel("Search Students: ");
        searchLbl.setForeground(Theme.TEXT_PRIMARY);
        searchField = new JTextField(20);
        searchField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                String text = searchField.getText().toLowerCase();
                if (currentSectionId == -1)
                    return;
                new Thread(() -> {
                    try {
                        List<Map<String, Object>> list = svc.getRoster(currentSectionId);
                        SwingUtilities.invokeLater(() -> {
                            stuModel.setRowCount(0);
                            for (Map<String, Object> m : list) {
                                String name = m.get("studentName").toString().toLowerCase();
                                String roll = m.get("rollNo").toString().toLowerCase();
                                if (name.contains(text) || roll.contains(text)) {
                                    stuModel.addRow(new Object[] {
                                            m.get("enrollmentId"),
                                            m.get("rollNo"),
                                            m.get("studentName"),
                                            m.get("attendance"),
                                            m.get("finalGrade")
                                    });
                                }
                            }
                        });
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }).start();
            }
        });
        searchBar.add(searchLbl);
        searchBar.add(searchField);

        edu.univ.erp.ui.components.ModernTable tblSec = new edu.univ.erp.ui.components.ModernTable();
        tblSecRef = tblSec;
        tblSec.setModel(secModel);
        edu.univ.erp.ui.components.ModernTable tblStu = new edu.univ.erp.ui.components.ModernTable();
        tblStuRef = tblStu;
        tblStu.setModel(stuModel);

        tblSec.getSelectionModel().addListSelectionListener(evnt -> {
            if (evnt.getValueIsAdjusting())
                return;
            int r = tblSec.getSelectedRow();
            if (r < 0)
                return;
            int secId = (int) secModel.getValueAt(r, 0);
            currentSectionId = secId;
            searchField.setText("");
            stuModel.setRowCount(0);
            new Thread(() -> {
                try {
                    List<Map<String, Object>> list = svc.getRoster(secId);
                    SwingUtilities.invokeLater(() -> {
                        for (Map<String, Object> m : list)
                            stuModel.addRow(new Object[] {
                                    m.get("enrollmentId"),
                                    m.get("rollNo"),
                                    m.get("studentName"),
                                    m.get("attendance"),
                                    m.get("finalGrade")
                            });
                    });
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }).start();
        });

        JPanel btm = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btm.setOpaque(false);
        ModernButton btnAttend = new ModernButton("Mark Attendance", true);
        btnAttend.addActionListener(e -> {
            int row = tblStu.getSelectedRow();
            if (row < 0) {
                ModernDialog.showInfo(this, "Attendance", "Please select a student");
                return;
            }
            int eid = (int) stuModel.getValueAt(row, 0);
            String dateStr = JOptionPane.showInputDialog(this, "Enter Date (YYYY-MM-DD):",
                    java.time.LocalDate.now().toString());
            if (dateStr == null)
                return;
            try {
                java.sql.Date d = java.sql.Date.valueOf(dateStr);
                int res = JOptionPane.showConfirmDialog(this, "Is the student present?", "Attendance Status",
                        JOptionPane.YES_NO_OPTION);
                boolean present = (res == JOptionPane.YES_OPTION);
                new AttendanceDAO().mark(eid, d, present);
                ModernDialog.showInfo(this, "Success", "Attendance recorded");

                tblSec.getSelectionModel().setSelectionInterval(tblSec.getSelectedRow(), tblSec.getSelectedRow());
            } catch (Exception ex) {
                ModernDialog.showInfo(this, "Error", "Invalid date format");
            }
        });

        ModernButton btnImport = new ModernButton("Import CSV", false);
        btnImport.addActionListener(e -> {
            int row = tblSec.getSelectedRow();
            if (row < 0)
                return;
            int sid = (int) secModel.getValueAt(row, 0);
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                String path = chooser.getSelectedFile().getAbsolutePath();
                String msg = svc.importAttendance(sid, path);
                ModernDialog.showInfo(this, "Import", msg);
                tblSec.getSelectionModel().setSelectionInterval(tblSec.getSelectedRow(), tblSec.getSelectedRow());
            }
        });

        btm.add(btnAttend);
        btm.add(btnImport);

        if (maintain_flag) {
            btnAttend.setEnabled(false);
            btnImport.setEnabled(false);
        }

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(tblSec),
                new JScrollPane(tblStu));
        split.setDividerLocation(400);
        split.setOpaque(false);
        split.setBorder(null);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(searchBar, BorderLayout.NORTH);
        centerPanel.add(split, BorderLayout.CENTER);
        centerPanel.add(btm, BorderLayout.SOUTH);

        p.add(centerPanel, BorderLayout.CENTER);
        return p;
    }

    private JPanel instructorGrading(boolean maintain_flag) {
        JPanel p = new JPanel(new BorderLayout(20, 20));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel inner = new JPanel(new BorderLayout(0, 15));
        inner.setOpaque(false);

        JLabel info = new JLabel("Use the Roster to select students and manage grades.");
        info.setForeground(Theme.TEXT_SECONDARY);
        inner.add(info, BorderLayout.NORTH);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        btnPanel.setOpaque(false);

        ModernButton btnGrade = new ModernButton("Assign Score", true);
        btnGrade.addActionListener(e -> {
            int row = tblStuRef.getSelectedRow();
            if (row < 0 || currentSectionId == -1) {
                ModernDialog.showInfo(this, "Grading", "Please select a student from the Roster first.");
                return;
            }
            int eid = (int) stuModel.getValueAt(row, 0);
            showComponentGradingDialog(eid, currentSectionId);
        });

        ModernButton btnViewDetailed = new ModernButton("View Detailed Grades", false);
        btnViewDetailed.addActionListener(e -> {
            if (currentSectionId == -1) {
                ModernDialog.showInfo(this, "Grading", "Please select a section first.");
                return;
            }
            showDetailedGradesDialog(currentSectionId);
        });

        ModernButton btnImportGrades = new ModernButton("Import Grades", false);
        btnImportGrades.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                String path = chooser.getSelectedFile().getAbsolutePath();
                String msg = svc.importGrades(path);
                ModernDialog.showInfo(this, "Import", msg);
                if (currentSectionId != -1) {
                    tblSecRef.getSelectionModel().setSelectionInterval(tblSecRef.getSelectedRow(),
                            tblSecRef.getSelectedRow());
                }
            }
        });

        ModernButton btnFinal = new ModernButton("Compute Finals", false);
        btnFinal.addActionListener(e -> {
            if (currentSectionId == -1) {
                ModernDialog.showInfo(this, "Grading", "Please select a section first.");
                return;
            }
            int res = JOptionPane.showConfirmDialog(this, "Compute final grades for all students in current section?",
                    "Finalize", JOptionPane.YES_NO_OPTION);
            if (res == JOptionPane.YES_OPTION) {
                List<Enrollment> list = enrDao.listBySection(currentSectionId);
                int count = 0;
                for (Enrollment enr : list) {
                    svc.computeFinal(enr.getEnrollmentId());
                    count++;
                }
                ModernDialog.showInfo(this, "Success", "Computed finals for " + count + " students");
                tblSecRef.getSelectionModel().setSelectionInterval(tblSecRef.getSelectedRow(),
                        tblSecRef.getSelectedRow());
            }
        });

        btnPanel.add(btnGrade);
        btnPanel.add(btnViewDetailed);
        btnPanel.add(btnImportGrades);
        btnPanel.add(btnFinal);
        inner.add(btnPanel, BorderLayout.CENTER);

        p.add(inner, BorderLayout.CENTER);

        if (maintain_flag) {
            btnGrade.setEnabled(false);
            btnFinal.setEnabled(false);
            btnImportGrades.setEnabled(false);
        }

        return p;
    }

    private void showComponentGradingDialog(int eid, int sid) {
        Map<String, Double> scheme = svc.getGradingScheme(sid);
        if (scheme.isEmpty()) {
            ModernDialog.showInfo(this, "Grading", "No grading scheme defined for this section.");
            return;
        }

        Map<String, Double> currentGrades = svc.getEnrollmentGrades(eid);

        JDialog dialog = new JDialog(this, "Component Grading", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(450, 400);
        dialog.setLocationRelativeTo(this);

        JPanel mainP = new JPanel(new GridLayout(0, 2, 12, 12));
        mainP.setBorder(new EmptyBorder(25, 25, 25, 25));
        mainP.setBackground(Theme.BG_CARD);

        java.util.Map<String, JTextField> fields = new java.util.HashMap<>();
        for (String comp : scheme.keySet()) {
            JLabel lbl = new JLabel("<html>" + comp + "<br><small>Weight: " + scheme.get(comp) + "%</small></html>");
            lbl.setForeground(Theme.TEXT_PRIMARY);

            Double existing = currentGrades.get(comp);
            JTextField txt = new JTextField(existing != null ? String.valueOf(existing) : "");

            mainP.add(lbl);
            mainP.add(txt);
            fields.put(comp, txt);
        }

        ModernButton btnSave = new ModernButton("Save Grades", true);
        btnSave.addActionListener(e -> {
            java.util.Map<String, Double> grades = new java.util.HashMap<>();
            try {
                for (String comp : fields.keySet()) {
                    String val = fields.get(comp).getText().trim();
                    if (!val.isEmpty()) {
                        double s = Double.parseDouble(val);
                        if (s < 0 || s > 100) {
                            ModernDialog.showInfo(dialog, "Validation Error",
                                    "Score for " + comp + " must be between 0 and 100.");
                            return;
                        }
                        grades.put(comp, s);
                    }
                }
                if (svc.saveComponentGrades(eid, grades)) {
                    ModernDialog.showInfo(dialog, "Success", "Grades saved successfully");
                    dialog.dispose();
                    tblSecRef.getSelectionModel().setSelectionInterval(tblSecRef.getSelectedRow(),
                            tblSecRef.getSelectedRow());
                }
            } catch (Exception ex) {
                ModernDialog.showInfo(dialog, "Error", "Invalid score format. Please enter numbers only.");
            }
        });

        dialog.add(new JScrollPane(mainP), BorderLayout.CENTER);
        JPanel btmP = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btmP.setOpaque(false);
        btmP.add(btnSave);
        dialog.add(btmP, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showDetailedGradesDialog(int sid) {
        JDialog dialog = new JDialog(this, "Detailed Grade Report", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(800, 500);
        dialog.setLocationRelativeTo(this);

        List<Map<String, Object>> data = svc.getDetailedGrades(sid);
        Map<String, Double> scheme = svc.getGradingScheme(sid);

        String[] cols = new String[3 + scheme.size() + 2];
        cols[0] = "EnrollmentID";
        cols[1] = "Roll No";
        cols[2] = "Name";
        int idx = 3;
        List<String> comps = new java.util.ArrayList<>(scheme.keySet());
        for (String c : comps)
            cols[idx++] = c;
        cols[idx++] = "Final Score";
        cols[idx++] = "Grade";

        DefaultTableModel model = new DefaultTableModel(cols, 0);
        for (Map<String, Object> row : data) {
            Object[] rData = new Object[cols.length];
            rData[0] = row.get("enrollmentId");
            rData[1] = row.get("rollNo");
            rData[2] = row.get("studentName");
            int cIdx = 3;
            for (String comp : comps)
                rData[cIdx++] = row.get(comp);
            rData[cIdx++] = String.format("%.2f", row.get("final"));
            rData[cIdx++] = row.get("letter");
            model.addRow(rData);
        }

        edu.univ.erp.ui.components.ModernTable table = new edu.univ.erp.ui.components.ModernTable();
        table.setModel(model);
        dialog.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btm = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btm.setOpaque(false);
        ModernButton btnExp = new ModernButton("Export Report", true);
        btnExp.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showSaveDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                try {
                    java.util.List<String[]> csvData = new java.util.ArrayList<>();
                    for (int i = 0; i < model.getRowCount(); i++) {
                        String[] line = new String[cols.length];
                        for (int j = 0; j < cols.length; j++)
                            line[j] = String.valueOf(model.getValueAt(i, j));
                        csvData.add(line);
                    }
                    edu.univ.erp.util.CSVUtil.writeSimpleCSV(chooser.getSelectedFile().getAbsolutePath(), csvData,
                            cols);
                    ModernDialog.showInfo(dialog, "Success", "Report exported");
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
        btm.add(btnExp);
        dialog.add(btm, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private ImageIcon safeIcon(String path, int size) {
        try {
            java.net.URL url = getClass().getResource(path);
            if (url != null) {
                ImageIcon original = new ImageIcon(url);
                Image img = original.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
                return new ImageIcon(img);
            }
        } catch (Exception e) {
        }
        return new ImageIcon();
    }

    private ImageIcon safeIcon(String path) {
        return safeIcon(path, 24);
    }
}
