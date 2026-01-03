package edu.univ.erp.service;

import edu.univ.erp.auth.Session;
import edu.univ.erp.dao.AttendanceDAO;
import edu.univ.erp.dao.CourseDAO;
import edu.univ.erp.dao.GradeDAO;
import edu.univ.erp.dao.EnrollmentDAO;
import edu.univ.erp.dao.SectionDAO;
import edu.univ.erp.dao.SettingsDAO;
import edu.univ.erp.domain.Section;
import edu.univ.erp.domain.AuthUser;
import edu.univ.erp.domain.Course;
import edu.univ.erp.domain.Enrollment;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudentService {
    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private final SectionDAO sectionDAO = new SectionDAO();
    private final SettingsDAO settingsDAO = new SettingsDAO();
    private final CourseDAO courseDAO = new CourseDAO();
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();
    private final edu.univ.erp.dao.FinalGradeDAO finalGradeDAO = new edu.univ.erp.dao.FinalGradeDAO();

    private double gradeToPoint(String letter) {
        if (letter == null)
            return 0.0;
        switch (letter.trim().toUpperCase()) {
            case "A+":
                return 10.0;
            case "A":
                return 10.0;
            case "A-":
                return 9.0;
            case "B":
                return 8.0;
            case "B-":
                return 7.0;
            case "C":
                return 6.0;
            case "C-":
                return 5.0;
            case "D":
                return 4.0;
            case "D-":
                return 3.0;
            case "F":
                return 0.0;
            default:
                return 0.0;
        }
    }

    public String register(int studentId, int sectionId) {
        AuthUser cur = Session.getCurrent();
        if (settingsDAO.isMaintenanceOn() && (cur == null || !cur.isAdmin())) {
            return ("System is undergoing maintenance, Registrations are disabled");
        }
        Section s = sectionDAO.findById(sectionId);
        if (s == null) {
            return ("Section not found");
        }
        if (enrollmentDAO.exists(studentId, sectionId)) {
            return ("Student is already enrolled");
        }
        int current = enrollmentDAO.countEnrolled(sectionId);
        if (current >= s.getCapacity()) {
            return ("Section is already full");
        }
        boolean ok = enrollmentDAO.insert(studentId, sectionId);
        return (ok ? "Enrolled successfully" : "Enrollment not sucessful(DB error)");
    }

    public String drop(int studentId, int sectionId) {
        AuthUser cur = Session.getCurrent();
        if (settingsDAO.isMaintenanceOn() && (cur == null || !cur.isAdmin())) {
            return ("System is undergoing maintenance, dropping is disabled");
        }
        Section s = sectionDAO.findById(sectionId);
        if (s == null)
            return ("Section not found");
        Date dd = s.getDropDeadline();
        if (dd != null) {
            LocalDate deadline = dd.toLocalDate();
            if (LocalDate.now().isAfter(deadline)) {
                return "Drop deadline passed";
            }
        }
        boolean ok = enrollmentDAO.drop(studentId, sectionId);
        return (ok ? "Dropped successfully" : "Dropping not sucessful");
    }

    public int getEnrolledCount(int studentId) {
        return enrollmentDAO.listByStudent(studentId).size();
    }

    public int getTotalCredits(int studentId) {
        List<Enrollment> enrollments = enrollmentDAO.listByStudent(studentId);
        int total = 0;
        for (Enrollment e : enrollments) {
            Section s = sectionDAO.findById(e.getSectionId());
            if (s != null) {
                Course c = courseDAO.findById(s.getCourseId());
                if (c != null) {
                    total += c.getCredits();
                }
            }
        }
        return total;
    }

    public double getAttendancePercentage(int studentId) {
        List<Enrollment> enrollments = enrollmentDAO.listByStudent(studentId);
        if (enrollments.isEmpty())
            return 0.0;
        double totalPct = 0;
        int count = 0;
        for (Enrollment e : enrollments) {
            totalPct += attendanceDAO.getAttendancePercentage(e.getEnrollmentId());
            count++;
        }
        return count == 0 ? 0.0 : totalPct / count;
    }

    public List<Map<String, Object>> getAcademicRecord(int studentId) {
        List<Map<String, Object>> records = new ArrayList<>();
        List<Enrollment> enrollments = enrollmentDAO.listByStudent(studentId);
        edu.univ.erp.dao.SectionGradingDAO sgDAO = new edu.univ.erp.dao.SectionGradingDAO();
        edu.univ.erp.dao.GradeDAO gradeDAO = new edu.univ.erp.dao.GradeDAO();

        for (Enrollment e : enrollments) {
            Map<String, Object> row = new HashMap<>();
            Section s = sectionDAO.findById(e.getSectionId());
            if (s != null) {
                Course c = courseDAO.findById(s.getCourseId());
                if (c != null) {
                    row.put("courseCode", c.getCode());
                    row.put("courseTitle", c.getTitle());
                }
                row.put("sectionId", s.getSectionId());
            }

            double attPct = attendanceDAO.getAttendancePercentage(e.getEnrollmentId());
            row.put("attendance", String.format("%.1f%%", attPct));

            List<edu.univ.erp.domain.SectionGradingComponent> scheme = sgDAO.listBySection(e.getSectionId());
            List<edu.univ.erp.domain.Grade> grades = gradeDAO.listByEnrollment(e.getEnrollmentId());

            Map<String, Double> scoreMap = new HashMap<>();
            for (edu.univ.erp.domain.Grade g : grades) {
                scoreMap.put(g.getComponent(), g.getScore());
            }

            StringBuilder sb = new StringBuilder("<html>");
            if (scheme.isEmpty()) {

                if (grades.isEmpty()) {
                    sb.append("No grades recorded");
                } else {
                    for (edu.univ.erp.domain.Grade g : grades) {
                        sb.append("• ").append(g.getComponent()).append(": ").append(g.getScore()).append("<br>");
                    }
                }
            } else {
                for (edu.univ.erp.domain.SectionGradingComponent comp : scheme) {
                    Double score = scoreMap.get(comp.getComponent());
                    sb.append("• <b>").append(comp.getComponent()).append("</b> (").append(comp.getWeight())
                            .append("%): ");
                    if (score != null) {
                        sb.append(score);
                    } else {
                        sb.append("<font color='gray'>Pending</font>");
                    }
                    sb.append("<br>");
                }
            }
            sb.append("</html>");
            row.put("marks", sb.toString());

            edu.univ.erp.domain.FinalGrade fg = finalGradeDAO.findByEnrollmentId(e.getEnrollmentId());
            row.put("finalGrade", (fg != null && fg.getLetterGrade() != null) ? fg.getLetterGrade() : "In Progress");

            records.add(row);
        }
        return records;
    }

    public double calculateCGPA(int studentId) {
        List<Enrollment> enrollments = enrollmentDAO.listByStudent(studentId);
        double totalPoints = 0;
        int totalCredits = 0;
        for (Enrollment e : enrollments) {
            edu.univ.erp.domain.FinalGrade fg = finalGradeDAO.findByEnrollmentId(e.getEnrollmentId());
            if (fg != null && fg.getLetterGrade() != null
                    && !"In Progress".equalsIgnoreCase(fg.getLetterGrade().trim())) {
                Section s = sectionDAO.findById(e.getSectionId());
                if (s != null) {
                    Course c = courseDAO.findById(s.getCourseId());
                    if (c != null) {
                        totalPoints += gradeToPoint(fg.getLetterGrade()) * c.getCredits();
                        totalCredits += c.getCredits();
                    }
                }
            }
        }
        return totalCredits == 0 ? 0.0 : totalPoints / totalCredits;
    }

    public double calculateSGPA(int studentId, String semester, int year) {
        List<Enrollment> enrollments = enrollmentDAO.listByStudent(studentId);
        double totalPoints = 0;
        int totalCredits = 0;
        for (Enrollment e : enrollments) {
            Section s = sectionDAO.findById(e.getSectionId());
            if (s != null && s.getSemester() != null && semester.trim().equalsIgnoreCase(s.getSemester().trim())
                    && s.getYear() == year) {
                edu.univ.erp.domain.FinalGrade fg = finalGradeDAO.findByEnrollmentId(e.getEnrollmentId());
                if (fg != null && fg.getLetterGrade() != null
                        && !"In Progress".equalsIgnoreCase(fg.getLetterGrade().trim())) {
                    Course c = courseDAO.findById(s.getCourseId());
                    if (c != null) {
                        totalPoints += gradeToPoint(fg.getLetterGrade()) * c.getCredits();
                        totalCredits += c.getCredits();
                    }
                }
            }
        }
        return totalCredits == 0 ? 0.0 : totalPoints / totalCredits;
    }

    public List<Map<String, Object>> getEnrolledCourseDetails(int studentId) {
        List<Map<String, Object>> list = new ArrayList<>();
        List<Enrollment> enrollments = enrollmentDAO.listByStudent(studentId);
        for (Enrollment e : enrollments) {
            Map<String, Object> map = new HashMap<>();
            map.put("enrollmentId", e.getEnrollmentId());
            map.put("sectionId", e.getSectionId());
            Section s = sectionDAO.findById(e.getSectionId());
            if (s != null) {
                map.put("room", s.getRoom());
                edu.univ.erp.domain.AuthUser inst = new edu.univ.erp.auth.AuthDAO().findById(s.getInstructorId());
                map.put("instructor", inst != null ? inst.getUsername() : "ID:" + s.getInstructorId());
                Course c = courseDAO.findById(s.getCourseId());
                if (c != null) {
                    map.put("courseCode", c.getCode());
                    map.put("courseTitle", c.getTitle());
                    map.put("credits", c.getCredits());
                }
            }
            list.add(map);
        }
        return list;
    }

    public void exportTranscript(int studentId, String path) throws Exception {
        List<Map<String, Object>> records = getAcademicRecord(studentId);
        List<String[]> csvData = new ArrayList<>();
        String[] header = { "Course Code", "Course Title", "Credits", "Attendance", "Final Grade" };

        int totalCredits = 0;
        double weightedPoints = 0;

        for (Map<String, Object> r : records) {
            String code = (String) r.get("courseCode");
            String title = (String) r.get("courseTitle");
            String att = (String) r.get("attendance");
            String grade = (String) r.get("finalGrade");
            Integer sid = (Integer) r.get("sectionId");

            int crc = 0;
            if (sid != null) {
                Section s = sectionDAO.findById(sid);
                if (s != null) {
                    Course c = courseDAO.findById(s.getCourseId());
                    if (c != null)
                        crc = c.getCredits();
                }
            }

            csvData.add(new String[] { code, title, String.valueOf(crc), att, grade });

            if (grade != null && !"In Progress".equalsIgnoreCase(grade.trim())) {
                weightedPoints += gradeToPoint(grade) * crc;
                totalCredits += crc;
            }
        }

        double gpa = totalCredits == 0 ? 0.0 : weightedPoints / totalCredits;
        csvData.add(new String[] { "" });
        csvData.add(new String[] { "Overall GPA:", String.format("%.2f", gpa) });

        edu.univ.erp.util.CSVUtil.writeSimpleCSV(path, csvData, header);
    }

    public List<Map<String, Object>> getFullAttendanceLog(int studentId) {
        List<Map<String, Object>> log = new ArrayList<>();
        List<Enrollment> enrollments = enrollmentDAO.listByStudent(studentId);
        for (Enrollment e : enrollments) {
            Section s = sectionDAO.findById(e.getSectionId());
            Course c = (s != null) ? courseDAO.findById(s.getCourseId()) : null;
            String courseName = (c != null) ? c.getCode() : "ID:" + e.getSectionId();

            List<edu.univ.erp.domain.Attendance> records = attendanceDAO.listByEnrollment(e.getEnrollmentId());
            for (edu.univ.erp.domain.Attendance a : records) {
                Map<String, Object> map = new HashMap<>();
                map.put("date", a.getDate());
                map.put("course", courseName);
                map.put("status", a.getStatus());
                log.add(map);
            }
        }
        log.sort((a, b) -> ((java.sql.Date) b.get("date")).compareTo((java.sql.Date) a.get("date")));
        return log;
    }
}
