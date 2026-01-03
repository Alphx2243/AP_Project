package edu.univ.erp.ui;

import edu.univ.erp.dao.*;
import edu.univ.erp.auth.Session;
import edu.univ.erp.domain.*;
import edu.univ.erp.service.StudentService;
import edu.univ.erp.ui.components.Sidebar;
import edu.univ.erp.ui.components.StatCard;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentDashboard extends JFrame {

    private final CourseDAO courseDAO = new CourseDAO();
    private final SectionDAO sectionDAO = new SectionDAO();
    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private final StudentService studentService = new StudentService();

    private final DefaultTableModel catalogModel = new DefaultTableModel(
            new Object[] { "SectionID", "CourseCode", "Title", "Credits", "Instructor", "Room" }, 0);
    private final DefaultTableModel enrolledModel = new DefaultTableModel(
            new Object[] { "EnrollmentID", "SectionID", "Code", "Title", "Credits", "Instructor", "Room" }, 0);
    private final DefaultTableModel timetableModel = new DefaultTableModel(
            new Object[] { "Time", "Mon", "Tue", "Wed", "Thu", "Fri" }, 0);
    private final DefaultTableModel academicModel = new DefaultTableModel(
            new Object[] { "Code", "Course Title", "Attendance", "Components", "Grade" }, 0);
    private final DefaultTableModel attendanceLogModel = new DefaultTableModel(
            new Object[] { "Date", "Course", "Status" }, 0);

    private AuthUser me;
    private JPanel contentCards;
    private CardLayout cardLayout;
    private StatCard statEnrolled, statCredits, statGPA, statCGPA;

    public StudentDashboard() {
        me = Session.getCurrent();
        if (me == null) {
            dispose();
            new LoginFrame().setVisible(true);
            return;
        }
        setTitle("Student Portal - IIIT Delhi");
        setSize(1280, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        boolean maintenanceOn = new SettingsDAO().isMaintenanceOn();
        initUI(maintenanceOn);
        loadcatalog();
        loadEnrolled();
        loadAcademicRecords();
        loadStats();
        loadTimetable();
        loadAttendanceLog();
    }

    private void initUI(boolean maintenanceOn) {
        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(Theme.BG_MAIN);

        cardLayout = new CardLayout();
        contentCards = new JPanel(cardLayout);
        contentCards.setOpaque(false);

        Sidebar sidebar = new Sidebar(key -> cardLayout.show(contentCards, key));
        sidebar.addItem("Overview", safeIcon("/icons/dashboard.png", 20), "OVERVIEW");
        sidebar.addItem("Catalog", safeIcon("/icons/academic.png", 20), "CATALOG");
        sidebar.addItem("My Courses", safeIcon("/icons/users.png", 20), "COURSES");
        sidebar.addItem("Academic", safeIcon("/icons/management.png", 20), "ACADEMIC");
        sidebar.addItem("Timetable", safeIcon("/icons/dashboard.png", 20), "TIMETABLE");
        sidebar.addItem("Attendance Log", safeIcon("/icons/management.png", 20), "ATTENDANCE_LOG");

        contentCards.add(studentOverview(), "OVERVIEW");
        contentCards.add(catalogPanel(maintenanceOn), "CATALOG");
        contentCards.add(enrolledPanel(maintenanceOn), "COURSES");
        contentCards.add(academicPanel(), "ACADEMIC");
        contentCards.add(timetablePanel(), "TIMETABLE");
        contentCards.add(attendanceLogPanel(), "ATTENDANCE_LOG");

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(15, 25, 15, 25));

        JLabel welcome = new JLabel("Welcome back, " + me.getUsername());
        welcome.setFont(Theme.TITLE_FONT.deriveFont(18f));
        welcome.setForeground(Theme.TEXT_PRIMARY);
        header.add(welcome, BorderLayout.WEST);

        edu.univ.erp.ui.components.ModernButton btnLogout = new edu.univ.erp.ui.components.ModernButton("Logout", false,
                safeIcon("/icons/logout.png", 18));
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
    }

    private JPanel studentOverview() {
        JPanel p = new JPanel(new BorderLayout(20, 20));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel stats = new JPanel(new GridLayout(1, 2, 20, 0));
        stats.setOpaque(false);
        statEnrolled = new StatCard("Enrolled", "...", safeIcon("/icons/academic.png", 24),
                Theme.PRIMARY);
        statCredits = new StatCard("Credits", "...", safeIcon("/icons/dashboard.png", 24),
                Theme.SUCCESS);
        stats.add(statEnrolled);
        stats.add(statCredits);

        JPanel row2 = new JPanel(new GridLayout(1, 2, 20, 0));
        row2.setOpaque(false);
        statGPA = new StatCard("GPA", "...", safeIcon("/icons/academic.png", 24), Theme.PRIMARY);
        statCGPA = new StatCard("CGPA", "...", safeIcon("/icons/academic.png", 24), Theme.SUCCESS);
        row2.add(statGPA);
        row2.add(statCGPA);

        JPanel statsContainer = new JPanel(new GridLayout(2, 1, 0, 20));
        statsContainer.setOpaque(false);
        statsContainer.add(stats);
        statsContainer.add(row2);

        p.add(statsContainer, BorderLayout.NORTH);

        edu.univ.erp.ui.components.ModernCard info = new edu.univ.erp.ui.components.ModernCard();
        info.setLayout(new BorderLayout());
        JLabel txt = new JLabel(
                "<html><body style='padding:20px'><h2>Winter 2025 Semester</h2><p>Registration window is currently active. Use the Catalog to find your courses.</p></body></html>");
        txt.setForeground(Theme.TEXT_PRIMARY);
        info.add(txt, BorderLayout.CENTER);
        p.add(info, BorderLayout.CENTER);

        return p;
    }

    private JPanel catalogPanel(boolean maintenanceOn) {
        JPanel p = new JPanel(new BorderLayout(15, 15));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(15, 25, 25, 25));

        edu.univ.erp.ui.components.ModernTable tbl = new edu.univ.erp.ui.components.ModernTable();
        tbl.setModel(catalogModel);
        p.add(new JScrollPane(tbl), BorderLayout.CENTER);

        edu.univ.erp.ui.components.ModernButton btn = new edu.univ.erp.ui.components.ModernButton("Enroll in Section",
                true);
        btn.addActionListener(e -> {
            int row = tbl.getSelectedRow();
            if (row < 0)
                return;
            int sid = (int) catalogModel.getValueAt(row, 0);
            try {
                String res = studentService.register(me.getUserId(), sid);
                edu.univ.erp.ui.components.ModernDialog.showInfo(this, "Enrollment", res);
                loadEnrolled();
                loadcatalog();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        if (maintenanceOn)
            btn.setEnabled(false);

        JPanel btm = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btm.setOpaque(false);
        btm.add(btn);
        p.add(btm, BorderLayout.SOUTH);

        return p;
    }

    private JPanel enrolledPanel(boolean maintenanceOn) {
        JPanel p = new JPanel(new BorderLayout(15, 15));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(15, 25, 25, 25));

        edu.univ.erp.ui.components.ModernTable tbl = new edu.univ.erp.ui.components.ModernTable();
        tbl.setModel(enrolledModel);
        p.add(new JScrollPane(tbl), BorderLayout.CENTER);

        edu.univ.erp.ui.components.ModernButton btnDrop = new edu.univ.erp.ui.components.ModernButton(
                "Drop Selected Course",
                false);
        btnDrop.addActionListener(e -> {
            int row = tbl.getSelectedRow();
            if (row < 0)
                return;
            int sid = (int) enrolledModel.getValueAt(row, 1);
            int res = JOptionPane.showConfirmDialog(this, "Are you sure you want to drop this course?", "Confirm Drop",
                    JOptionPane.YES_NO_OPTION);
            if (res == JOptionPane.YES_OPTION) {
                String msg = studentService.drop(me.getUserId(), sid);
                edu.univ.erp.ui.components.ModernDialog.showInfo(this, "De-enrollment", msg);
                loadEnrolled();
                loadcatalog();
                loadStats();
                loadAcademicRecords();
                loadTimetable();
            }
        });

        if (maintenanceOn)
            btnDrop.setEnabled(false);

        JPanel btm = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btm.setOpaque(false);
        btm.add(btnDrop);
        p.add(btm, BorderLayout.SOUTH);

        return p;
    }

    private JPanel academicPanel() {
        JPanel p = new JPanel(new BorderLayout(15, 15));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(15, 25, 25, 25));

        edu.univ.erp.ui.components.ModernTable tbl = new edu.univ.erp.ui.components.ModernTable();
        tbl.setModel(academicModel);
        tbl.setRowHeight(80);
        p.add(new JScrollPane(tbl), BorderLayout.CENTER);

        edu.univ.erp.ui.components.ModernButton btnExport = new edu.univ.erp.ui.components.ModernButton(
                "Export Transcript",
                true);
        btnExport.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Save Transcript CSV");
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                java.io.File file = chooser.getSelectedFile();
                String path = file.getAbsolutePath();
                if (!path.toLowerCase().endsWith(".csv"))
                    path += ".csv";
                try {
                    studentService.exportTranscript(me.getUserId(), path);
                    edu.univ.erp.ui.components.ModernDialog.showInfo(this, "Export Success",
                            "Transcript saved to: " + path);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    edu.univ.erp.ui.components.ModernDialog.showInfo(this, "Export Error", ex.getMessage());
                }
            }
        });

        JPanel btm = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btm.setOpaque(false);
        btm.add(btnExport);
        p.add(btm, BorderLayout.SOUTH);

        return p;
    }

    private JPanel timetablePanel() {
        JPanel p = new JPanel(new BorderLayout(15, 15));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(15, 25, 25, 25));

        edu.univ.erp.ui.components.ModernTable tbl = new edu.univ.erp.ui.components.ModernTable();
        tbl.setModel(timetableModel);
        tbl.setRowHeight(60);

        tbl.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row,
                        column);
                l.setHorizontalAlignment(SwingConstants.CENTER);
                if (column == 0) {
                    l.setBackground(Theme.SIDEBAR_BG);
                    l.setForeground(Theme.TEXT_SECONDARY);
                    l.setFont(l.getFont().deriveFont(Font.BOLD));
                } else if (value != null && !value.toString().isEmpty()) {
                    l.setBackground(
                            new Color(Theme.PRIMARY.getRed(), Theme.PRIMARY.getGreen(), Theme.PRIMARY.getBlue(), 30));
                    l.setForeground(Theme.PRIMARY);
                    l.setBorder(BorderFactory.createMatteBorder(1, 1, 1, 1, Theme.PRIMARY));
                } else {
                    l.setBackground(row % 2 == 0 ? Theme.BG_CARD : Theme.BG_MAIN);
                    l.setForeground(Theme.TEXT_PRIMARY);
                    l.setBorder(null);
                }
                return l;
            }
        });

        p.add(new JScrollPane(tbl), BorderLayout.CENTER);
        return p;
    }

    private JPanel attendanceLogPanel() {
        JPanel p = new JPanel(new BorderLayout(15, 15));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(15, 25, 25, 25));

        edu.univ.erp.ui.components.ModernTable tbl = new edu.univ.erp.ui.components.ModernTable();
        tbl.setModel(attendanceLogModel);
        p.add(new JScrollPane(tbl), BorderLayout.CENTER);
        return p;
    }

    private void loadcatalog() {
        new Thread(() -> {
            try {
                List<Section> list = sectionDAO.findAll();
                SwingUtilities.invokeLater(() -> {
                    catalogModel.setRowCount(0);
                    for (Section s : list) {
                        Course c = courseDAO.findById(s.getCourseId());
                        String instName = "TBD";
                        if (s.getInstructorId() != null) {
                            edu.univ.erp.domain.AuthUser inst = new edu.univ.erp.auth.AuthDAO()
                                    .findById(s.getInstructorId());
                            if (inst != null)
                                instName = inst.getUsername();
                            else
                                instName = "ID:" + s.getInstructorId();
                        }
                        if (c != null)
                            catalogModel.addRow(new Object[] { s.getSectionId(), c.getCode(), c.getTitle(),
                                    c.getCredits(), "Prof. " + instName, s.getRoom() });
                    }
                });
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }

    private void loadEnrolled() {
        new Thread(() -> {
            try {
                java.util.List<java.util.Map<String, Object>> list = studentService
                        .getEnrolledCourseDetails(me.getUserId());
                SwingUtilities.invokeLater(() -> {
                    enrolledModel.setRowCount(0);
                    for (java.util.Map<String, Object> m : list)
                        enrolledModel.addRow(new Object[] {
                                m.get("enrollmentId"),
                                m.get("sectionId"),
                                m.get("courseCode"),
                                m.get("courseTitle"),
                                m.get("credits"),
                                "Prof. " + m.get("instructor"),
                                m.get("room")
                        });
                });
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }

    private void loadAcademicRecords() {
        new Thread(() -> {
            try {
                java.util.List<java.util.Map<String, Object>> records = studentService
                        .getAcademicRecord(me.getUserId());
                SwingUtilities.invokeLater(() -> {
                    academicModel.setRowCount(0);
                    for (java.util.Map<String, Object> r : records) {
                        academicModel.addRow(new Object[] {
                                r.get("courseCode"),
                                r.get("courseTitle"),
                                r.get("attendance"),
                                r.get("marks"),
                                r.get("finalGrade")
                        });
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void loadStats() {
        new Thread(() -> {
            try {
                int count = studentService.getEnrolledCount(me.getUserId());
                int credits = studentService.getTotalCredits(me.getUserId());
                double cgpa = studentService.calculateCGPA(me.getUserId());

                String currentSem = "";
                int currentYear = 0;

                java.util.List<Enrollment> enrollments = enrollmentDAO.listByStudent(me.getUserId());
                for (Enrollment e : enrollments) {
                    Section s = sectionDAO.findById(e.getSectionId());
                    if (s != null) {
                        if (currentSem.isEmpty()) {
                            currentSem = s.getSemester();
                            currentYear = s.getYear();
                            continue;
                        }
                        boolean isNewer = false;
                        if (s.getYear() > currentYear) {
                            isNewer = true;
                        } else if (s.getYear() == currentYear) {
                            int newP = getSemPriority(s.getSemester());
                            int oldP = getSemPriority(currentSem);
                            if (newP > oldP)
                                isNewer = true;
                        }
                        if (isNewer) {
                            currentSem = s.getSemester();
                            currentYear = s.getYear();
                        }
                    }
                }
                double sgpa = studentService.calculateSGPA(me.getUserId(), currentSem, currentYear);

                SwingUtilities.invokeLater(() -> {
                    if (statEnrolled != null)
                        statEnrolled.setValue(String.valueOf(count));
                    if (statCredits != null)
                        statCredits.setValue(String.valueOf(credits));
                    if (statGPA != null)
                        statGPA.setValue(String.format("%.2f", sgpa));
                    if (statCGPA != null)
                        statCGPA.setValue(String.format("%.2f", cgpa));
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private int getSemPriority(String sem) {
        if (sem == null)
            return -1;
        String s = sem.toLowerCase();
        if (s.contains("winter"))
            return 3;
        if (s.contains("summer"))
            return 2;
        if (s.contains("fall") || s.contains("autumn") || s.contains("monsoon"))
            return 1;
        if (s.contains("spring"))
            return 0;
        return -1;
    }

    private void loadTimetable() {
        new Thread(() -> {
            try {
                java.util.List<edu.univ.erp.domain.Enrollment> enrollments = enrollmentDAO
                        .listByStudent(me.getUserId());

                Object[][] gridData = new Object[10][6];
                String[] times = { "08:00", "09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00",
                        "17:00" };
                for (int i = 0; i < 10; i++) {
                    gridData[i][0] = times[i];
                    for (int j = 1; j < 6; j++)
                        gridData[i][j] = "";
                }

                for (edu.univ.erp.domain.Enrollment en : enrollments) {
                    edu.univ.erp.domain.Section s = sectionDAO.findById(en.getSectionId());
                    if (s != null) {
                        edu.univ.erp.domain.Course c = courseDAO.findById(s.getCourseId());
                        String meetingsJson = s.getMeetings();
                        if (meetingsJson != null && !meetingsJson.isEmpty() && c != null) {

                            java.util.regex.Pattern objPat = java.util.regex.Pattern.compile("\\{([^\\}]+)\\}");
                            java.util.regex.Matcher objMat = objPat.matcher(meetingsJson);

                            while (objMat.find()) {
                                String contentObj = objMat.group(1);
                                java.util.Map<String, String> kv = new java.util.HashMap<>();
                                java.util.regex.Pattern kvPat = java.util.regex.Pattern
                                        .compile("\"([^\"]+)\"\\s*:\\s*\"([^\"]+)\"");
                                java.util.regex.Matcher kvMat = kvPat.matcher(contentObj);
                                while (kvMat.find()) {
                                    kv.put(kvMat.group(1), kvMat.group(2));
                                }

                                String dayStr = kv.get("day_of_week");
                                if (dayStr == null)
                                    dayStr = kv.get("day");
                                String startStr = kv.get("start_time");
                                if (startStr == null)
                                    startStr = kv.get("start");
                                String endStr = kv.get("end_time");
                                if (endStr == null)
                                    endStr = kv.get("end");
                                String roomStr = kv.get("room") != null ? kv.get("room") : "TBD";
                                String typeStr = kv.get("class_type") != null ? kv.get("class_type") : "Class";

                                if (dayStr != null && startStr != null) {
                                    int dayIdx = -1;
                                    String dLower = dayStr.toLowerCase();
                                    if (dLower.contains("mon"))
                                        dayIdx = 1;
                                    else if (dLower.contains("tue"))
                                        dayIdx = 2;
                                    else if (dLower.contains("wed"))
                                        dayIdx = 3;
                                    else if (dLower.contains("thu"))
                                        dayIdx = 4;
                                    else if (dLower.contains("fri"))
                                        dayIdx = 5;

                                    if (dayIdx != -1) {
                                        try {
                                            int hour = Integer.parseInt(startStr.split(":")[0]);
                                            int rowIdx = hour - 8;
                                            if (rowIdx >= 0 && rowIdx < 10) {
                                                String content = gridData[rowIdx][dayIdx].toString();
                                                if (!content.isEmpty())
                                                    content = content.replace("</html>", "<br>");
                                                else
                                                    content = "<html><center>";

                                                gridData[rowIdx][dayIdx] = content + c.getCode() + " (" + typeStr
                                                        + ")<br>" + roomStr + "</center></html>";

                                                if (endStr != null) {
                                                    int endH = Integer.parseInt(endStr.split(":")[0]);
                                                    for (int h = hour + 1; h < endH; h++) {
                                                        int nextRow = h - 8;
                                                        if (nextRow >= 0 && nextRow < 10) {
                                                            gridData[nextRow][dayIdx] = "<html><center>^<br>(</center></html>";
                                                        }
                                                    }
                                                }
                                            }
                                        } catch (Exception ex) {
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                SwingUtilities.invokeLater(() -> {
                    timetableModel.setRowCount(0);
                    for (Object[] row : gridData) {
                        timetableModel.addRow(row);
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void loadAttendanceLog() {
        new Thread(() -> {
            try {
                java.util.List<java.util.Map<String, Object>> log = studentService.getFullAttendanceLog(me.getUserId());
                SwingUtilities.invokeLater(() -> {
                    attendanceLogModel.setRowCount(0);
                    for (java.util.Map<String, Object> m : log) {
                        attendanceLogModel.addRow(new Object[] {
                                m.get("date"),
                                m.get("course"),
                                m.get("status")
                        });
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private ImageIcon safeIcon(String path, int size) {
        try {
            java.net.URL url = getClass().getResource(path);
            if (url != null) {
                ImageIcon original = new ImageIcon(url);
                Image img = original.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
                return new ImageIcon(img);
            }
            System.err.println("Icon not found: " + path);
        } catch (Exception e) {
        }
        return new ImageIcon();
    }

    private ImageIcon safeIcon(String path) {
        return safeIcon(path, 24);
    }
}
