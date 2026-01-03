package edu.univ.erp.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import javax.swing.ImageIcon;
import java.util.List;
import java.sql.Date;
import java.util.ArrayList;
import edu.univ.erp.auth.Session;
import edu.univ.erp.domain.AuthUser;
import edu.univ.erp.domain.Course;
import edu.univ.erp.domain.Section;
import edu.univ.erp.service.AdminService;
import edu.univ.erp.ui.components.Sidebar;

public class AdminDashboard extends JFrame {
    private final AdminService svc = new AdminService();
    private final SectionTableModel secModel = new SectionTableModel();
    private final SectionTableModel fullSecModel = new SectionTableModel();
    private final CourseTableModel courseModel = new CourseTableModel();
    private final CourseTableModel fullCourseModel = new CourseTableModel();
    private final UserTableModel userModel = new UserTableModel();
    private final UnifiedUserTableModel repoUserModel = new UnifiedUserTableModel();
    private List<Section> curSecs = new ArrayList<>();
    private List<Course> allCourses = new ArrayList<>();
    private List<AuthUser> allUsers = new ArrayList<>();
    private final List<UnifiedUser> unifiedUsers = new ArrayList<>();

    private JPanel contentCards;
    private CardLayout cardLayout;

    public AdminDashboard() {
        setTitle("IIIT-DELHI ERP System");
        setSize(1280, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        init();
        loadCourses();
        loadUsers();
    }

    private void init() {
        AuthUser me = Session.getCurrent();
        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(Theme.BG_MAIN);

        cardLayout = new CardLayout();
        contentCards = new JPanel(cardLayout);
        contentCards.setOpaque(false);

        Sidebar sidebar = new Sidebar(key -> {
            cardLayout.show(contentCards, key);
            if ("GLOBAL".equals(key)) {
                loadCourses();
                loadUsers();
            }
        });
        sidebar.addItem("Overview", safeIcon("/icons/dashboard.png", 20), "OVERVIEW");
        sidebar.addItem("User Space", safeIcon("/icons/users.png", 20), "USERS");
        sidebar.addItem("Management Center", safeIcon("/icons/management.png", 20),
                "MANAGEMENT");
        sidebar.addItem("Global Repository", safeIcon("/icons/dashboard.png", 20), "GLOBAL");
        sidebar.addItem("Settings", safeIcon("/icons/settings.png", 20), "SETTINGS");

        contentCards.add(overviewPanel(), "OVERVIEW");
        contentCards.add(usersPanel(), "USERS");
        contentCards.add(managementPanel(), "MANAGEMENT");
        contentCards.add(fullExplorerPanel(), "GLOBAL");
        contentCards.add(settingsPanel(), "SETTINGS");

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG_MAIN);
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

    private JPanel overviewPanel() {
        JPanel p = new JPanel(new BorderLayout(20, 20));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 20, 0));
        statsGrid.setOpaque(false);

        statsGrid.add(new edu.univ.erp.ui.components.StatCard("Total Students", String.valueOf(svc.getStudentCount()),
                safeIcon("/icons/users.png", 24), Theme.PRIMARY));
        statsGrid.add(
                new edu.univ.erp.ui.components.StatCard("Total Instructors", String.valueOf(svc.getInstructorCount()),
                        safeIcon("/icons/users.png", 24), Theme.SUCCESS));
        statsGrid.add(new edu.univ.erp.ui.components.StatCard("Total Courses", String.valueOf(svc.getCourseCount()),
                safeIcon("/icons/academic.png", 24), Theme.ACCENT));
        statsGrid.add(new edu.univ.erp.ui.components.StatCard("Active Sections", String.valueOf(svc.getSectionCount()),
                safeIcon("/icons/management.png", 24), Theme.WARNING));

        p.add(statsGrid, BorderLayout.NORTH);

        edu.univ.erp.ui.components.ModernCard welcomeCard = new edu.univ.erp.ui.components.ModernCard();
        welcomeCard.setLayout(new BorderLayout());
        JLabel welcomeTxt = new JLabel(
                "<html><body style='padding:20px'><h2>System Overview</h2><p>Manage users, academic units, and system settings from the sidebar.</p></body></html>");
        welcomeTxt.setForeground(Theme.TEXT_PRIMARY);
        welcomeCard.add(welcomeTxt, BorderLayout.CENTER);

        p.add(welcomeCard, BorderLayout.CENTER);

        return p;
    }

    private void loadCourses() {
        allCourses = svc.getAllCourses();
        if (allCourses == null)
            allCourses = new ArrayList<>();
        courseModel.setCourses(allCourses);
        fullCourseModel.setCourses(allCourses);
        loadAllSections();
    }

    private void loadAllSections() {
        List<Section> all = svc.getAllSections();
        if (all == null)
            all = new ArrayList<>();
        fullSecModel.setSections(all);
    }

    private void loadUsers() {
        allUsers = svc.getAllUsers();
        userModel.setUsers(allUsers);
        loadUnifiedUsers();
    }

    private void loadSecsForCourse(int cid) {
        curSecs = svc.getSectionsForCourse(cid);
        if (curSecs == null)
            curSecs = new ArrayList<>();
        secModel.setSections(curSecs);
        loadAllSections();
    }

    private void loadUnifiedUsers() {
        unifiedUsers.clear();
        List<AuthUser> auths = svc.getAllUsers();
        java.util.Map<Integer, String[]> sMap = svc.getStudentInfoMap();
        java.util.Map<Integer, String> iMap = svc.getInstructorInfoMap();

        for (AuthUser a : auths) {
            UnifiedUser u = new UnifiedUser();
            u.userId = a.getUserId();
            u.username = a.getUsername();
            u.role = a.getRole();

            if ("STUDENT".equalsIgnoreCase(u.role) && sMap.containsKey(u.userId)) {
                String[] info = sMap.get(u.userId);
                u.rollNo = info[0];
                u.program = info[1];
                u.year = Integer.parseInt(info[2]);
            } else if ("INSTRUCTOR".equalsIgnoreCase(u.role) && iMap.containsKey(u.userId)) {
                u.department = iMap.get(u.userId);
            }
            unifiedUsers.add(u);
        }
        repoUserModel.setUsers(unifiedUsers);
    }

    private JPanel usersPanel() {
        JPanel container = new JPanel(new BorderLayout(20, 20));
        container.setOpaque(false);
        container.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel leftPanel = new JPanel(new BorderLayout(20, 20));
        leftPanel.setOpaque(false);

        edu.univ.erp.ui.components.ModernCard formCard = new edu.univ.erp.ui.components.ModernCard();
        formCard.setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Create New Account");
        title.setFont(Theme.SUBTITLE_FONT);
        title.setForeground(Theme.PRIMARY);
        formCard.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(7, 2, 15, 8));
        grid.setOpaque(false);

        JTextField tfU = new JTextField();
        JPasswordField pfP = new JPasswordField();
        JComboBox<String> cbR = new JComboBox<>(new String[] { "STUDENT", "INSTRUCTOR", "ADMIN" });
        JTextField tfRoll = new JTextField();
        JTextField tfProg = new JTextField();
        JTextField tfYear = new JTextField();
        JTextField tfDept = new JTextField();

        JLabel[] labels = {
                new JLabel("Username:"), new JLabel("Password:"), new JLabel("Role:"),
                new JLabel("Roll No:"), new JLabel("Program:"), new JLabel("Year:"),
                new JLabel("Department:")
        };
        for (JLabel l : labels) {
            l.setForeground(Theme.TEXT_PRIMARY);
            l.setFont(Theme.MAIN_FONT.deriveFont(Font.BOLD));
        }

        grid.add(labels[0]);
        grid.add(tfU);
        grid.add(labels[1]);
        grid.add(pfP);
        grid.add(labels[2]);
        grid.add(cbR);
        grid.add(labels[3]);
        grid.add(tfRoll);
        grid.add(labels[4]);
        grid.add(tfProg);
        grid.add(labels[5]);
        grid.add(tfYear);
        grid.add(labels[6]);
        grid.add(tfDept);

        edu.univ.erp.ui.components.ModernButton btnCreate = new edu.univ.erp.ui.components.ModernButton(
                "Create Account", true);
        btnCreate.addActionListener(e -> {
            String un = tfU.getText().trim(), role = (String) cbR.getSelectedItem(),
                    pw = new String(pfP.getPassword()).trim();
            if (un.isEmpty() || pw.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fields required");
                return;
            }
            int yrVal = 0;
            String extra = null, prog = null;
            if ("STUDENT".equals(role)) {
                extra = tfRoll.getText().trim();
                prog = tfProg.getText().trim();
                try {
                    yrVal = Integer.parseInt(tfYear.getText().trim());
                } catch (Exception ex) {
                    yrVal = 1;
                }
            } else if ("INSTRUCTOR".equals(role)) {
                extra = tfDept.getText().trim();
            }
            int id = svc.createAuthUser(un, role, pw, extra, prog, yrVal);
            if (id > 0) {
                JOptionPane.showMessageDialog(this, "User ID " + id + " created");
                tfU.setText("");
                pfP.setText("");
                loadUsers();
            } else
                JOptionPane.showMessageDialog(this, "Creation failed");
        });

        formCard.add(grid, BorderLayout.CENTER);
        JPanel pwr = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pwr.setOpaque(false);
        pwr.add(btnCreate);
        formCard.add(pwr, BorderLayout.SOUTH);

        edu.univ.erp.ui.components.ModernCard actionsCard = new edu.univ.erp.ui.components.ModernCard();
        actionsCard.setLayout(new BorderLayout(10, 10));
        JLabel actTitle = new JLabel("User Actions");
        actTitle.setFont(Theme.SUBTITLE_FONT);
        actTitle.setForeground(Theme.PRIMARY);
        actionsCard.add(actTitle, BorderLayout.NORTH);

        JPanel actGrid = new JPanel(new GridLayout(2, 1, 10, 10));
        actGrid.setOpaque(false);

        edu.univ.erp.ui.components.ModernButton btnEdit = new edu.univ.erp.ui.components.ModernButton(
                "Modify Selected User Details", false);
        btnEdit.addActionListener(evnt -> {
            int r = userTable.getSelectedRow();
            if (r < 0) {
                onEditUser();
            } else {
                AuthUser u = userModel.getUserAt(r);
                if (u != null)
                    performUserEdit(u);
            }
        });

        edu.univ.erp.ui.components.ModernButton btnDel = new edu.univ.erp.ui.components.ModernButton(
                "Delete Selected User", false);
        btnDel.addActionListener(evnt -> {
            int r = userTable.getSelectedRow();
            if (r < 0) {
                String un = JOptionPane.showInputDialog(this, "Enter username to delete:");
                if (un != null && !un.trim().isEmpty()) {
                    if (svc.deleteUserByUsername(un.trim())) {
                        JOptionPane.showMessageDialog(this, "User deleted");
                        loadUsers();
                    } else
                        JOptionPane.showMessageDialog(this, "Failed to delete user");
                }
            } else {
                AuthUser u = userModel.getUserAt(r);
                if (u != null) {
                    if (u.getUserId() == Session.getCurrent().getUserId()) {
                        JOptionPane.showMessageDialog(this, "Admin cannot delete itself!");
                        return;
                    }
                    int conf = JOptionPane.showConfirmDialog(this, "Delete user " + u.getUsername() + "?", "Confirm",
                            JOptionPane.YES_NO_OPTION);
                    if (conf == JOptionPane.YES_OPTION) {
                        if (svc.deleteUserById(u.getUserId())) {
                            JOptionPane.showMessageDialog(this, "User deleted");
                            loadUsers();
                        } else
                            JOptionPane.showMessageDialog(this, "Failed to delete user");
                    }
                }
            }
        });

        actGrid.add(btnEdit);
        actGrid.add(btnDel);
        actionsCard.add(actGrid, BorderLayout.CENTER);

        leftPanel.add(formCard, BorderLayout.NORTH);
        leftPanel.add(actionsCard, BorderLayout.CENTER);

        edu.univ.erp.ui.components.ModernCard tableCard = new edu.univ.erp.ui.components.ModernCard();
        tableCard.setLayout(new BorderLayout(10, 10));
        JLabel listTitle = new JLabel("All Registered Users");
        listTitle.setFont(Theme.SUBTITLE_FONT);
        listTitle.setForeground(Theme.PRIMARY);
        tableCard.add(listTitle, BorderLayout.NORTH);

        userTable = new edu.univ.erp.ui.components.ModernTable();
        userTable.setModel(userModel);
        tableCard.add(new JScrollPane(userTable), BorderLayout.CENTER);

        container.add(leftPanel, BorderLayout.WEST);
        container.add(tableCard, BorderLayout.CENTER);
        return container;
    }

    private edu.univ.erp.ui.components.ModernTable userTable;

    private void onEditUser() {
        String un = JOptionPane.showInputDialog(this, "Enter username to edit:");
        if (un == null)
            return;
        un = un.trim();
        if (un.length() == 0) {
            JOptionPane.showMessageDialog(this, "Username cannot be empty");
            return;
        }
        AuthUser u = svc.findUserByUsername(un);
        if (u == null) {
            JOptionPane.showMessageDialog(this, "User not found: " + un);
            return;
        }
        performUserEdit(u);
    }

    private void performUserEdit(AuthUser u) {
        String r = u.getRole();
        JPanel outerPanel = new JPanel(new BorderLayout(10, 10));
        outerPanel.setBackground(Theme.BG_CARD);

        JPanel authPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        authPanel.setBackground(Theme.BG_CARD);
        authPanel.setBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Theme.PRIMARY), "Auth Info"));

        JTextField tfUsername = new JTextField(u.getUsername());
        tfUsername.setEditable(false);
        JComboBox<String> cbRole = new JComboBox<>(new String[] { "STUDENT", "INSTRUCTOR", "ADMIN" });
        cbRole.setSelectedItem(r.toUpperCase());
        JPasswordField pfPass = new JPasswordField();

        authPanel.add(new JLabel("Username (Read Only):") {
            {
                setForeground(Theme.TEXT_PRIMARY);
            }
        });
        authPanel.add(tfUsername);
        authPanel.add(new JLabel("Role:") {
            {
                setForeground(Theme.TEXT_PRIMARY);
            }
        });
        authPanel.add(cbRole);
        authPanel.add(new JLabel("New Password (Leave blank to keep):") {
            {
                setForeground(Theme.TEXT_PRIMARY);
            }
        });
        authPanel.add(pfPass);

        outerPanel.add(authPanel, BorderLayout.NORTH);

        JPanel infoPanel = new JPanel();
        infoPanel.setBackground(Theme.BG_CARD);
        JTextField tfRoll = null, tfProg = null, tfYear = null, tfDept = null;

        if ("STUDENT".equalsIgnoreCase(r)) {
            infoPanel.setLayout(new GridLayout(3, 2, 10, 10));
            infoPanel.setBorder(
                    BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Theme.PRIMARY), "Student Info"));

            UnifiedUser cur = null;
            for (UnifiedUser uu : unifiedUsers)
                if (uu.userId == u.getUserId())
                    cur = uu;

            tfRoll = new JTextField(cur != null ? cur.rollNo : "");
            tfProg = new JTextField(cur != null ? cur.program : "");
            tfYear = new JTextField(cur != null && cur.year != null ? String.valueOf(cur.year) : "");

            infoPanel.add(new JLabel("Roll Number:") {
                {
                    setForeground(Theme.TEXT_PRIMARY);
                }
            });
            infoPanel.add(tfRoll);
            infoPanel.add(new JLabel("Program:") {
                {
                    setForeground(Theme.TEXT_PRIMARY);
                }
            });
            infoPanel.add(tfProg);
            infoPanel.add(new JLabel("Year:") {
                {
                    setForeground(Theme.TEXT_PRIMARY);
                }
            });
            infoPanel.add(tfYear);
        } else if ("INSTRUCTOR".equalsIgnoreCase(r)) {
            infoPanel.setLayout(new GridLayout(1, 2, 10, 10));
            infoPanel.setBorder(
                    BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Theme.PRIMARY), "Instructor Info"));

            UnifiedUser cur = null;
            for (UnifiedUser uu : unifiedUsers)
                if (uu.userId == u.getUserId())
                    cur = uu;

            tfDept = new JTextField(cur != null ? cur.department : "");
            infoPanel.add(new JLabel("Department:") {
                {
                    setForeground(Theme.TEXT_PRIMARY);
                }
            });
            infoPanel.add(tfDept);
        }

        if (infoPanel.getLayout() != null) {
            outerPanel.add(infoPanel, BorderLayout.CENTER);
        }

        int result = JOptionPane.showConfirmDialog(this, outerPanel, "Edit User: " + u.getUsername(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String newRole = (String) cbRole.getSelectedItem();
            String newPass = new String(pfPass.getPassword()).trim();

            svc.updateUserAuth(u.getUserId(), newRole, newPass);

            if ("STUDENT".equalsIgnoreCase(r)) {
                UnifiedUser cur = null;
                for (UnifiedUser uu : unifiedUsers)
                    if (uu.userId == u.getUserId())
                        cur = uu;

                String rl = tfRoll.getText().trim();
                String pg = tfProg.getText().trim();
                String yrStr = tfYear.getText().trim();

                if (rl.isEmpty() && cur != null)
                    rl = cur.rollNo;
                if (pg.isEmpty() && cur != null)
                    pg = cur.program;
                Integer yr = (cur != null) ? cur.year : 1;
                if (!yrStr.isEmpty()) {
                    try {
                        yr = Integer.parseInt(yrStr);
                    } catch (Exception ex) {
                    }
                }

                svc.updateStudentInfo(u.getUserId(), rl, pg, yr);
            } else if ("INSTRUCTOR".equalsIgnoreCase(r)) {
                UnifiedUser cur = null;
                for (UnifiedUser uu : unifiedUsers)
                    if (uu.userId == u.getUserId())
                        cur = uu;

                String d = tfDept.getText().trim();
                if (d.isEmpty() && cur != null)
                    d = cur.department;
                svc.updateInstructorInfo(u.getUserId(), d);
            }
            JOptionPane.showMessageDialog(this, "User updated");
            loadUsers();
        }
    }

    private JPanel managementPanel() {
        JPanel p = new JPanel(new BorderLayout(20, 20));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(25, 25, 25, 25));

        edu.univ.erp.ui.components.ModernTable tblCourses = new edu.univ.erp.ui.components.ModernTable();
        tblCourses.setModel(courseModel);
        edu.univ.erp.ui.components.ModernTable tblSecs = new edu.univ.erp.ui.components.ModernTable();
        tblSecs.setModel(secModel);

        tblSecs.setFillsViewportHeight(true);
        tblCourses.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tblCourses.getSelectionModel().addListSelectionListener(evnt -> {
            if (!evnt.getValueIsAdjusting()) {
                int r = tblCourses.getSelectedRow();
                if (r >= 0) {
                    Course c = courseModel.getCourseAt(r);
                    if (c != null)
                        loadSecsForCourse(c.getCourseId());
                } else
                    secModel.setSections(null);
            }
        });

        JScrollPane cScroll = new JScrollPane(tblCourses), sScroll = new JScrollPane(tblSecs);
        cScroll.setBorder(BorderFactory.createEmptyBorder());
        sScroll.setBorder(BorderFactory.createEmptyBorder());

        edu.univ.erp.ui.components.ModernCard cCard = new edu.univ.erp.ui.components.ModernCard();
        cCard.setLayout(new BorderLayout(10, 10));
        JLabel lC = new JLabel("Course Registry", JLabel.CENTER);
        lC.setForeground(Theme.PRIMARY);
        lC.setFont(Theme.SUBTITLE_FONT);
        cCard.add(lC, BorderLayout.NORTH);
        cCard.add(cScroll, BorderLayout.CENTER);

        edu.univ.erp.ui.components.ModernCard sCard = new edu.univ.erp.ui.components.ModernCard();
        sCard.setLayout(new BorderLayout(10, 10));
        JLabel lS = new JLabel("Active Sections", JLabel.CENTER);
        lS.setForeground(Theme.PRIMARY);
        lS.setFont(Theme.SUBTITLE_FONT);
        sCard.add(lS, BorderLayout.NORTH);
        sCard.add(sScroll, BorderLayout.CENTER);

        JPanel twinPanel = new JPanel(new GridLayout(1, 2, 25, 0));
        twinPanel.setOpaque(false);
        twinPanel.add(cCard);
        twinPanel.add(sCard);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        actions.setOpaque(false);

        edu.univ.erp.ui.components.ModernButton btnEditC = new edu.univ.erp.ui.components.ModernButton("Edit Course",
                true);
        edu.univ.erp.ui.components.ModernButton btnDelC = new edu.univ.erp.ui.components.ModernButton("Delete Course",
                false);
        edu.univ.erp.ui.components.ModernButton btnEditS = new edu.univ.erp.ui.components.ModernButton("Edit Section",
                true);
        edu.univ.erp.ui.components.ModernButton btnDelS = new edu.univ.erp.ui.components.ModernButton("Delete Section",
                false);

        edu.univ.erp.ui.components.ModernButton btnAddC = new edu.univ.erp.ui.components.ModernButton("Create Course",
                true);
        edu.univ.erp.ui.components.ModernButton btnAddS = new edu.univ.erp.ui.components.ModernButton("Create Section",
                true);

        btnAddC.addActionListener(ev -> {
            JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
            panel.setBackground(Theme.BG_CARD);
            JTextField tC = new JTextField(), tT = new JTextField(), tCr = new JTextField();
            String[] names = { "Course Code:", "Course Title:", "Credits:" };
            JTextField[] fields = { tC, tT, tCr };
            for (int i = 0; i < 3; i++) {
                JLabel l = new JLabel(names[i]);
                l.setForeground(Theme.TEXT_PRIMARY);
                panel.add(l);
                panel.add(fields[i]);
            }
            if (JOptionPane.showConfirmDialog(this, panel, "Create Course",
                    JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    Course c = new Course();
                    c.setCode(tC.getText().trim());
                    c.setTitle(tT.getText().trim());
                    c.setCredits(Integer.parseInt(tCr.getText().trim()));
                    int id = svc.createCourse(c);
                    if (id > 0) {
                        JOptionPane.showMessageDialog(this, "Course created with ID: " + id);
                        loadCourses();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Validation Error: check credits");
                }
            }
        });

        btnAddS.addActionListener(ev -> {
            svc.fixSchema();
            int r = tblCourses.getSelectedRow();
            if (r < 0) {
                JOptionPane.showMessageDialog(this, "Select a course first");
                return;
            }
            Course c = courseModel.getCourseAt(r);

            JPanel mainPanel = new JPanel(new java.awt.BorderLayout(10, 10));
            mainPanel.setBackground(Theme.BG_CARD);

            JPanel genPanel = new JPanel(new GridLayout(6, 2, 5, 5));
            genPanel.setBackground(Theme.BG_CARD);
            JTextField tI = new JTextField("0"), tCp = new JTextField("50"),
                    tSe = new JTextField("Spring 2026"), tY = new JTextField("2026"),
                    tD = new JTextField("2026-06-30"), tSch = new JTextField("quiz1:30,midsem:30,endsem:40");

            String[] genLabels = { "Inst ID:", "Capacity:", "Semester:", "Year:", "Deadline:", "Grading (k:v,...):" };
            JTextField[] genFields = { tI, tCp, tSe, tY, tD, tSch };
            for (int i = 0; i < 6; i++) {
                JLabel l = new JLabel(genLabels[i]);
                l.setForeground(Theme.TEXT_PRIMARY);
                genPanel.add(l);
                genPanel.add(genFields[i]);
            }
            mainPanel.add(genPanel, java.awt.BorderLayout.NORTH);

            JPanel meetContainer = new JPanel();
            meetContainer.setLayout(new javax.swing.BoxLayout(meetContainer, javax.swing.BoxLayout.Y_AXIS));
            meetContainer.setBackground(Theme.BG_CARD);
            java.util.List<JTextField[]> rows = new java.util.ArrayList<>();

            java.util.function.Consumer<String> addRow = (type) -> {
                JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
                row.setBackground(Theme.BG_CARD);
                JTextField fTy = new JTextField(type, 6);
                JTextField fRm = new JTextField("LHC-101", 6);
                JTextField fDy = new JTextField("Monday", 6);
                JTextField fSt = new JTextField("09:00:00", 6);
                JTextField fEn = new JTextField("10:30:00", 6);
                row.add(new JLabel("Type:"));
                row.add(fTy);
                row.add(new JLabel("Room:"));
                row.add(fRm);
                row.add(new JLabel("Day:"));
                row.add(fDy);
                row.add(new JLabel("Start:"));
                row.add(fSt);
                row.add(new JLabel("End:"));
                row.add(fEn);

                edu.univ.erp.ui.components.ModernButton btnRem = new edu.univ.erp.ui.components.ModernButton("X",
                        false);
                btnRem.setMargin(new java.awt.Insets(2, 5, 2, 5));
                btnRem.addActionListener(x -> {
                    meetContainer.remove(row);
                    rows.removeIf(arr -> arr[0] == fTy);
                    meetContainer.revalidate();
                    meetContainer.repaint();
                });
                row.add(btnRem);

                rows.add(new JTextField[] { fTy, fRm, fDy, fSt, fEn });
                meetContainer.add(row);
                meetContainer.revalidate();
                meetContainer.repaint();
            };

            addRow.accept("Lecture");

            JPanel meetWrapper = new JPanel(new java.awt.BorderLayout());
            meetWrapper.setBackground(Theme.BG_CARD);
            meetWrapper.add(new JScrollPane(meetContainer), java.awt.BorderLayout.CENTER);

            edu.univ.erp.ui.components.ModernButton btnAddM = new edu.univ.erp.ui.components.ModernButton("Add Meeting",
                    true);
            btnAddM.addActionListener(x -> addRow.accept("Lecture"));
            meetWrapper.add(btnAddM, java.awt.BorderLayout.SOUTH);

            mainPanel.add(meetWrapper, java.awt.BorderLayout.CENTER);
            mainPanel.setPreferredSize(new java.awt.Dimension(800, 500));

            if (JOptionPane.showConfirmDialog(this, mainPanel, "Create Section for " + c.getCode(),
                    JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    String instStr = tI.getText().trim();
                    if (instStr.isEmpty())
                        throw new Exception("Instructor ID required");
                    int instId = Integer.parseInt(instStr);

                    String capStr = tCp.getText().trim();
                    if (capStr.isEmpty())
                        throw new Exception("Capacity required");
                    int cap = Integer.parseInt(capStr);

                    String yrStr = tY.getText().trim();
                    if (yrStr.isEmpty())
                        throw new Exception("Year required");
                    int yr = Integer.parseInt(yrStr);

                    Section s = new Section();
                    s.setCourseId(c.getCourseId());
                    s.setInstructorId(instId);
                    s.setCapacity(cap);
                    s.setSemester(tSe.getText().trim());
                    s.setYear(yr);
                    s.setDropDeadline(java.sql.Date.valueOf(tD.getText().trim()));

                    StringBuilder sb = new StringBuilder("[");
                    for (int i = 0; i < rows.size(); i++) {
                        JTextField[] f = rows.get(i);
                        sb.append(String.format(
                                "{\"class_type\":\"%s\",\"room\":\"%s\",\"day_of_week\":\"%s\",\"start_time\":\"%s\",\"end_time\":\"%s\"}",
                                f[0].getText(), f[1].getText(), f[2].getText(), f[3].getText(), f[4].getText()));
                        if (i < rows.size() - 1)
                            sb.append(",");
                    }
                    sb.append("]");
                    s.setMeetings(sb.toString());
                    if (!rows.isEmpty())
                        s.setClassType(rows.get(0)[0].getText());

                    int sid = svc.createSectionWithGrading(s, tSch.getText());
                    if (sid > 0) {
                        JOptionPane.showMessageDialog(this, "Section created with ID: " + sid);
                        loadSecsForCourse(c.getCourseId());
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Input Error: check ID, Year, Deadline/Time format");
                    ex.printStackTrace();
                }
            }
        });

        btnEditC.addActionListener(ev -> {
            int r = tblCourses.getSelectedRow();
            if (r < 0) {
                JOptionPane.showMessageDialog(this, "Select a course");
                return;
            }
            Course c = courseModel.getCourseAt(r);
            if (c == null)
                return;
            JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
            panel.setBackground(Theme.BG_CARD);
            JTextField tC = new JTextField(c.getCode()), tT = new JTextField(c.getTitle()),
                    tCr = new JTextField(String.valueOf(c.getCredits()));
            String[] names = { "Course Code:", "Course Title:", "Credits:" };
            JTextField[] fields = { tC, tT, tCr };
            for (int i = 0; i < 3; i++) {
                JLabel l = new JLabel(names[i]);
                l.setForeground(Theme.TEXT_PRIMARY);
                panel.add(l);
                panel.add(fields[i]);
            }
            if (JOptionPane.showConfirmDialog(this, panel, "Edit Course",
                    JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    c.setCode(tC.getText().trim());
                    c.setTitle(tT.getText().trim());
                    c.setCredits(Integer.parseInt(tCr.getText().trim()));
                    if (svc.updateCourse(c)) {
                        JOptionPane.showMessageDialog(this, "Course Updated");
                        loadCourses();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Validation Error");
                }
            }
        });

        btnDelC.addActionListener(ev -> {
            int r = tblCourses.getSelectedRow();
            if (r < 0)
                return;
            Course c = courseModel.getCourseAt(r);
            if (JOptionPane.showConfirmDialog(this, "Delete " + c.getCode() + "?", "Confirm",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                if (svc.deleteCourse(c.getCourseId())) {
                    loadCourses();
                    secModel.setSections(null);
                }
            }
        });

        btnEditS.addActionListener(ev -> {
            int r = tblSecs.getSelectedRow();
            if (r < 0)
                return;
            Section s = secModel.getSectionAt(r);
            JPanel panel = new JPanel(new GridLayout(6, 2, 8, 8));
            panel.setBackground(Theme.BG_CARD);
            panel.setPreferredSize(new Dimension(450, 320));
            JTextField tI = new JTextField(String.valueOf(s.getInstructorId())),
                    tCp = new JTextField(String.valueOf(s.getCapacity())),
                    tSe = new JTextField(s.getSemester()), tY = new JTextField(String.valueOf(s.getYear())),
                    tD = new JTextField(String.valueOf(s.getDropDeadline())), tM = new JTextField(s.getMeetings());
            String[] labels = { "Instructor ID:", "Capacity:", "Semester:", "Year:", "Drop Deadline:",
                    "Meetings JSON:" };
            JTextField[] fields = { tI, tCp, tSe, tY, tD, tM };
            for (int i = 0; i < 6; i++) {
                JLabel l = new JLabel(labels[i]);
                l.setForeground(Theme.TEXT_PRIMARY);
                panel.add(l);
                panel.add(fields[i]);
            }
            if (JOptionPane.showConfirmDialog(this, panel, "Edit Section",
                    JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    String instStr = tI.getText().trim();
                    if (instStr.isEmpty())
                        throw new Exception("Instructor ID required");
                    s.setInstructorId(Integer.parseInt(instStr));

                    String capStr = tCp.getText().trim();
                    if (capStr.isEmpty())
                        throw new Exception("Capacity required");
                    s.setCapacity(Integer.parseInt(capStr));

                    String yrStr = tY.getText().trim();
                    if (yrStr.isEmpty())
                        throw new Exception("Year required");
                    s.setYear(Integer.parseInt(yrStr));

                    s.setSemester(tSe.getText().trim());
                    s.setDropDeadline(java.sql.Date.valueOf(tD.getText().trim()));
                    s.setMeetings(tM.getText().trim());
                    if (svc.updateSection(s))
                        loadSecsForCourse(s.getCourseId());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Validation Error: " + ex.getMessage());
                }
            }
        });

        btnDelS.addActionListener(ev -> {
            int r = tblSecs.getSelectedRow();
            if (r < 0)
                return;
            Section s = secModel.getSectionAt(r);
            if (JOptionPane.showConfirmDialog(this, "Delete Section?", "Confirm",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                if (svc.deleteSection(s.getSectionId())) {
                    loadSecsForCourse(s.getCourseId());
                    loadAllSections();
                }
            }
        });

        actions.add(btnAddC);
        actions.add(btnEditC);
        actions.add(btnDelC);
        actions.add(new JSeparator(JSeparator.VERTICAL));
        actions.add(btnAddS);
        actions.add(btnEditS);
        actions.add(btnDelS);

        p.add(twinPanel, BorderLayout.CENTER);
        p.add(actions, BorderLayout.SOUTH);
        return p;
    }

    private JPanel fullExplorerPanel() {
        JPanel p = new JPanel(new BorderLayout(20, 20));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(25, 25, 25, 25));

        JTabbedPane detailedTabs = new JTabbedPane();
        detailedTabs.setFont(Theme.MAIN_FONT);

        JPanel uPanel = new JPanel(new BorderLayout(10, 10));
        uPanel.setOpaque(false);
        JTable tblU = new edu.univ.erp.ui.components.ModernTable();
        tblU.setModel(repoUserModel);
        uPanel.add(new JScrollPane(tblU), BorderLayout.CENTER);
        detailedTabs.addTab("Full User Roster", uPanel);

        JPanel cPanel = new JPanel(new BorderLayout(10, 10));
        cPanel.setOpaque(false);
        JTable tblC = new edu.univ.erp.ui.components.ModernTable();
        tblC.setModel(fullCourseModel);
        cPanel.add(new JScrollPane(tblC), BorderLayout.CENTER);
        detailedTabs.addTab("Course Catalog", cPanel);

        JPanel sPanel = new JPanel(new BorderLayout(10, 10));
        sPanel.setOpaque(false);
        JTable tblS = new edu.univ.erp.ui.components.ModernTable();
        tblS.setModel(fullSecModel);
        sPanel.add(new JScrollPane(tblS), BorderLayout.CENTER);
        detailedTabs.addTab("Section Roster", sPanel);

        p.add(detailedTabs, BorderLayout.CENTER);
        return p;
    }

    private JPanel settingsPanel() {
        JPanel container = new JPanel(new BorderLayout());
        container.setOpaque(false);
        container.setBorder(new EmptyBorder(25, 25, 25, 25));

        edu.univ.erp.ui.components.ModernCard card = new edu.univ.erp.ui.components.ModernCard();
        card.setLayout(new BorderLayout(15, 15));

        JLabel titleLbl = new JLabel("System Maintenance & Control");
        titleLbl.setFont(Theme.SUBTITLE_FONT);
        titleLbl.setForeground(Theme.PRIMARY);
        card.add(titleLbl, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        contentPanel.setOpaque(false);

        JLabel infoLbl = new JLabel(
                "<html>Manage system-wide maintenance mode. When enabled, non-admin users<br>will be restricted from making many changes.</html>");
        infoLbl.setForeground(Theme.TEXT_SECONDARY);
        contentPanel.add(infoLbl);

        JPanel btnsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        btnsPanel.setOpaque(false);
        edu.univ.erp.ui.components.ModernButton btnOn = new edu.univ.erp.ui.components.ModernButton(
                "Enable Maintenance", true);
        edu.univ.erp.ui.components.ModernButton btnOff = new edu.univ.erp.ui.components.ModernButton(
                "Disable Maintenance", false);

        btnOn.addActionListener(evnt -> {
            boolean ok = svc.setMaintenance(true);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Maintenance mode active");
                infoLbl.setText(
                        "<html>Status: <font color='red'>ACTIVE</font><br>Manage system-wide maintenance mode.</html>");
            } else
                JOptionPane.showMessageDialog(this, "Failed to toggle");
        });
        btnOff.addActionListener(evnt -> {
            boolean ok = svc.setMaintenance(false);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Maintenance mode off");
                infoLbl.setText(
                        "<html>Status: <font color='green'>INACTIVE</font><br>Manage system-wide maintenance mode.</html>");
            } else
                JOptionPane.showMessageDialog(this, "Failed to toggle");
        });

        
        boolean currentM = new edu.univ.erp.dao.SettingsDAO().isMaintenanceOn();
        infoLbl.setText("<html>Status: "
                + (currentM ? "<font color='red'>ACTIVE</font>" : "<font color='green'>INACTIVE</font>")
                + "<br>Manage system-wide maintenance mode.</html>");

        btnsPanel.add(btnOn);
        btnsPanel.add(btnOff);
        contentPanel.add(btnsPanel);

        card.add(contentPanel, BorderLayout.CENTER);
        container.add(card, BorderLayout.NORTH);

        edu.univ.erp.ui.components.ModernCard securityCard = new edu.univ.erp.ui.components.ModernCard();
        securityCard.setLayout(new BorderLayout(15, 15));

        JLabel secTitle = new JLabel("Security Settings");
        secTitle.setFont(Theme.SUBTITLE_FONT);
        secTitle.setForeground(Theme.PRIMARY);
        securityCard.add(secTitle, BorderLayout.NORTH);

        JPanel secContent = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        secContent.setOpaque(false);

        edu.univ.erp.ui.components.ModernButton btnChangePass = new edu.univ.erp.ui.components.ModernButton(
                "Change My Password", true);
        btnChangePass.addActionListener(evnt -> {
            JPasswordField pf1 = new JPasswordField();
            JPasswordField pf2 = new JPasswordField();
            Object[] message = {
                    "New Password:", pf1,
                    "Confirm Password:", pf2
            };
            int option = JOptionPane.showConfirmDialog(this, message, "Change Password", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                String p1 = new String(pf1.getPassword());
                String p2 = new String(pf2.getPassword());
                if (p1.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Password cannot be empty");
                } else if (!p1.equals(p2)) {
                    JOptionPane.showMessageDialog(this, "Passwords do not match");
                } else {
                    if (svc.updateUserAuth(Session.getCurrent().getUserId(), null, p1)) {
                        JOptionPane.showMessageDialog(this, "Password changed successfully");
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to change password");
                    }
                }
            }
        });

        secContent.add(btnChangePass);
        securityCard.add(secContent, BorderLayout.CENTER);

        container.add(securityCard, BorderLayout.CENTER);

        return container;
    }

    public static class UnifiedUser {
        public int userId;
        public String username, role, rollNo, program, department;
        public Integer year;
    }

    private static class UnifiedUserTableModel extends AbstractTableModel {
        private final String[] cols = { "ID", "Username", "Role", "Roll No", "Program", "Dept", "Year" };
        private List<UnifiedUser> data = new ArrayList<>();

        public void setUsers(List<UnifiedUser> l) {
            this.data = l != null ? l : new ArrayList<>();
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return data.size();
        }

        @Override
        public int getColumnCount() {
            return cols.length;
        }

        @Override
        public String getColumnName(int c) {
            return cols[c];
        }

        @Override
        public Object getValueAt(int r, int c) {
            UnifiedUser u = data.get(r);
            switch (c) {
                case 0:
                    return u.userId;
                case 1:
                    return u.username;
                case 2:
                    return u.role;
                case 3:
                    return u.rollNo == null ? "-" : u.rollNo;
                case 4:
                    return u.program == null ? "-" : u.program;
                case 5:
                    return u.department == null ? "-" : u.department;
                case 6:
                    return u.year == null ? "-" : u.year;
                default:
                    return null;
            }
        }
    }

    private class UserTableModel extends AbstractTableModel {
        private final String[] cols = { "ID", "Username", "Role" };
        private List<AuthUser> users = new ArrayList<>();

        public void setUsers(List<AuthUser> l) {
            this.users = l != null ? l : new ArrayList<>();
            fireTableDataChanged();
        }

        public AuthUser getUserAt(int r) {
            return (r >= 0 && r < users.size()) ? users.get(r) : null;
        }

        @Override
        public int getRowCount() {
            return users.size();
        }

        @Override
        public int getColumnCount() {
            return cols.length;
        }

        @Override
        public Object getValueAt(int r, int c) {
            AuthUser u = users.get(r);
            switch (c) {
                case 0:
                    return u.getUserId();
                case 1:
                    return u.getUsername();
                case 2:
                    return u.getRole();
                default:
                    return null;
            }
        }

        @Override
        public String getColumnName(int c) {
            return cols[c];
        }
    }

    private static class CourseTableModel extends AbstractTableModel {
        private final String[] cols = { "ID", "Code", "Title", "Credits" };
        private List<Course> data = new ArrayList<>();

        void setCourses(List<Course> c) {
            data = c != null ? c : new ArrayList<>();
            fireTableDataChanged();
        }

        Course getCourseAt(int r) {
            if (r < 0 || r >= data.size())
                return null;
            return data.get(r);
        }

        @Override
        public int getRowCount() {
            return data.size();
        }

        @Override
        public int getColumnCount() {
            return cols.length;
        }

        @Override
        public String getColumnName(int c) {
            return cols[c];
        }

        @Override
        public Object getValueAt(int r, int c) {
            Course x = data.get(r);
            switch (c) {
                case 0:
                    return x.getCourseId();
                case 1:
                    return x.getCode();
                case 2:
                    return x.getTitle();
                case 3:
                    return x.getCredits();
                default:
                    return "";
            }
        }
    }

    private static class SectionTableModel extends AbstractTableModel {
        private final String[] cols = { "Section ID", "Type", "Course ID", "Instructor ID", "Capacity", "Semester",
                "Year",
                "Drop Deadline", "Meetings" };
        private List<Section> data = new ArrayList<>();

        void setSections(List<Section> s) {
            data = (s != null ? s : new ArrayList<>());
            fireTableDataChanged();
        }

        Section getSectionAt(int r) {
            if (r < 0 || r >= data.size())
                return null;
            return data.get(r);
        }

        @Override
        public int getRowCount() {
            return data.size();
        }

        @Override
        public int getColumnCount() {
            return cols.length;
        }

        @Override
        public String getColumnName(int c) {
            return cols[c];
        }

        @Override
        public Object getValueAt(int r, int c) {
            Section s = data.get(r);
            switch (c) {
                case 0:
                    return s.getSectionId();
                case 1:
                    return s.getClassType() == null ? "Lecture" : s.getClassType();
                case 2:
                    return s.getCourseId();
                case 3:
                    return s.getInstructorId();
                case 4:
                    return s.getCapacity();
                case 5:
                    return s.getSemester();
                case 6:
                    return s.getYear();
                case 7:
                    return s.getDropDeadline();
                case 8:
                    return s.getMeetings();
                default:
                    return "";
            }
        }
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

}
