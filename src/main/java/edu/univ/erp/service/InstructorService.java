package edu.univ.erp.service;

import edu.univ.erp.dao.FinalGradeDAO;
import edu.univ.erp.dao.SectionDAO;
import edu.univ.erp.dao.GradeDAO;
import edu.univ.erp.dao.EnrollmentDAO;
import edu.univ.erp.dao.GradeDAO;
import edu.univ.erp.domain.Grade;
import edu.univ.erp.domain.Section;
import edu.univ.erp.dao.SectionGradingDAO;
import edu.univ.erp.domain.SectionGradingComponent;
import edu.univ.erp.domain.Enrollment;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InstructorService {
    private final GradeDAO gradeDAO = new GradeDAO();
    private final FinalGradeDAO finalGradeDAO = new FinalGradeDAO();
    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private final SectionGradingDAO sectionGradingDAO = new SectionGradingDAO();
    private final edu.univ.erp.dao.AttendanceDAO attendanceDAO = new edu.univ.erp.dao.AttendanceDAO();
    private final edu.univ.erp.dao.CourseDAO courseDAO = new edu.univ.erp.dao.CourseDAO();
    private final edu.univ.erp.auth.AuthDAO authDAO = new edu.univ.erp.auth.AuthDAO();
    private final edu.univ.erp.dao.StudentDAO studentDAO = new edu.univ.erp.dao.StudentDAO();

    public boolean enterScore(int enrollmentId, String component, double score) {
        return gradeDAO.upsertGrade(enrollmentId, component, score);
    }

    public synchronized String computeFinal(int eid) {
        Enrollment enr = enrollmentDAO.findById(eid);
        if (enr == null)
            return "Enrollment not found";
        int sid = enr.getSectionId();

        Map<String, Double> weights = getGradingScheme(sid);
        if (weights == null || weights.size() == 0)
            return "No grading scheme defined for this section";

        List<Grade> grades = gradeDAO.listByEnrollment(eid);
        if (grades.size() == 0)
            return "Grades not given";

        Map<String, Double> scoreByComp = new HashMap<>();
        for (Grade it : grades)
            scoreByComp.put(it.getComponent(), it.getScore());
        double tot = 0.0, res = 0.0;
        for (double w : weights.values())
            tot += w;

        if (tot <= 0.0)
            return "Invalid grading scheme: total weight <1";

        StringBuilder detail = new StringBuilder("Computed as weighted average of percentage:\n");
        boolean fst = true;
        for (Map.Entry<String, Double> entry : weights.entrySet()) {
            String comp = entry.getKey();

            double w = entry.getValue();
            Double sc = scoreByComp.get(comp);
            if (sc == null)
                sc = 0.0;

            res += sc; 
            if (!fst)
                detail.append(", ");
            fst = false;
            detail.append(comp).append("=")
                    .append(String.format("%.2f", sc)).append("%");
        }
        
        
        String letter = toLetter(res);

        boolean ok = finalGradeDAO.upsertFinal(eid, res, letter);
        if (!ok)
            return "Cant save final grade";

        return "Final computed: " + String.format("%.2f", res) + "% (" + letter + ")\n" + detail;
    }

    private String toLetter(double s) {
        if (s >= 95)
            return "A+";
        if (s >= 90)
            return "A";
        if (s >= 85)
            return "A-";
        if (s >= 80)
            return "B+";
        if (s >= 75)
            return "B";
        if (s >= 70)
            return "B-";
        if (s >= 65)
            return "C+";
        if (s >= 60)
            return "C";
        if (s >= 55)
            return "C-";
        if (s >= 50)
            return "D+";
        if (s >= 45)
            return "D";
        if (s >= 40)
            return "D-";
        return "F";
    }

    public List<Section> getSectionsForInstructor(int instructorId) {
        return (new SectionDAO().findByInstructorId(instructorId));
    }

    public String saveGradingScheme(int sid, Map<String, Double> weights) {
        double tot = 0.0;
        if (weights == null || weights.size() == 0) {
            return "No weights provided";
        }
        for (double it : weights.values())
            tot += it;
        if (tot <= 0.0)
            return "Total weight must be positive";
        boolean ok = sectionGradingDAO.replaceScheme(sid, weights);
        return ok ? "Grading scheme saved" : "Error saving grading scheme";
    }

    public Map<String, Double> getGradingScheme(int sid) {
        List<SectionGradingComponent> list = sectionGradingDAO.listBySection(sid);
        Map<String, Double> map = new HashMap<>();
        for (SectionGradingComponent it : list)
            map.put(it.getComponent(), it.getWeight());

        return map;
    }

    public Map<String, Object> getInstructorStats(int instructorId) {
        List<Section> sections = getSectionsForInstructor(instructorId);
        int totalStudents = 0;
        double totalAttendance = 0;
        int attendanceCount = 0;
        int passCount = 0;
        int gradedCount = 0;

        for (Section s : sections) {
            List<Enrollment> enrollments = enrollmentDAO.listBySection(s.getSectionId());
            totalStudents += enrollments.size();
            for (Enrollment e : enrollments) {
                totalAttendance += attendanceDAO.getAttendancePercentage(e.getEnrollmentId());
                attendanceCount++;

                edu.univ.erp.domain.FinalGrade fg = finalGradeDAO.findByEnrollmentId(e.getEnrollmentId());
                if (fg != null && fg.getLetterGrade() != null) {
                    gradedCount++;
                    if (!fg.getLetterGrade().equalsIgnoreCase("F"))
                        passCount++;
                }
            }
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("sections", (double) sections.size());
        stats.put("students", (double) totalStudents);
        stats.put("avgAttendance", attendanceCount == 0 ? 0.0 : totalAttendance / attendanceCount);
        stats.put("passRate", gradedCount == 0 ? 0.0 : (double) passCount / gradedCount * 100);
        return stats;
    }

    public List<Map<String, Object>> getRoster(int sectionId) {
        java.util.List<Map<String, Object>> roster = new java.util.ArrayList<>();
        List<Enrollment> enrollments = enrollmentDAO.listBySection(sectionId);
        for (Enrollment e : enrollments) {
            Map<String, Object> item = new HashMap<>();
            item.put("enrollmentId", e.getEnrollmentId());
            item.put("studentId", e.getStudentId());

            String rollNo = studentDAO.getRollNo(e.getStudentId());
            item.put("rollNo", rollNo == null || rollNo.isEmpty() ? "N/A" : rollNo);

            edu.univ.erp.domain.AuthUser u = authDAO.findById(e.getStudentId());
            item.put("studentName", u != null ? u.getUsername() : "ID:" + e.getStudentId());

            item.put("attendance", String.format("%.1f%%", attendanceDAO.getAttendancePercentage(e.getEnrollmentId())));

            edu.univ.erp.domain.FinalGrade fg = finalGradeDAO.findByEnrollmentId(e.getEnrollmentId());
            item.put("finalGrade", fg != null ? fg.getLetterGrade() : "N/A");
            roster.add(item);
        }
        return roster;
    }

    public Map<String, Double> getEnrollmentGrades(int eid) {
        List<edu.univ.erp.domain.Grade> list = gradeDAO.listByEnrollment(eid);
        Map<String, Double> map = new HashMap<>();
        for (edu.univ.erp.domain.Grade g : list) {
            map.put(g.getComponent(), g.getScore());
        }
        return map;
    }

    public String importAttendance(int sectionId, String csvPath) {
        try {
            java.util.List<String[]> data = edu.univ.erp.util.CSVUtil.readCSV(csvPath);
            int count = 0;

            for (String[] row : data) {
                if (row.length < 3)
                    continue;
                try {
                    int eid = Integer.parseInt(row[0]);
                    java.sql.Date d = java.sql.Date.valueOf(row[1]);
                    boolean p = row[2].equalsIgnoreCase("P") || row[2].equalsIgnoreCase("Present");
                    attendanceDAO.mark(eid, d, p);
                    count++;
                } catch (Exception ex) {
                }
            }
            return "Imported " + count + " attendance records";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    public String importGrades(String csvPath) {
        try {
            java.util.List<String[]> data = edu.univ.erp.util.CSVUtil.readCSV(csvPath);
            int count = 0;

            for (String[] row : data) {
                if (row.length < 3)
                    continue;
                try {
                    int eid = Integer.parseInt(row[0].trim());
                    String comp = row[1].trim();
                    double score = Double.parseDouble(row[2].trim());
                    if (gradeDAO.upsertGrade(eid, comp, score))
                        count++;
                } catch (Exception ex) {
                }
            }
            return "Imported " + count + " grade records";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    public boolean saveComponentGrades(int eid, Map<String, Double> grades) {
        boolean ok = true;
        for (Map.Entry<String, Double> entry : grades.entrySet()) {
            if (!gradeDAO.upsertGrade(eid, entry.getKey(), entry.getValue()))
                ok = false;
        }
        return ok;
    }

    public double getClassAverage(int sectionId) {
        List<Enrollment> enrollments = enrollmentDAO.listBySection(sectionId);
        if (enrollments.isEmpty())
            return 0.0;
        double total = 0;
        int count = 0;
        for (Enrollment e : enrollments) {
            edu.univ.erp.domain.FinalGrade fg = finalGradeDAO.findByEnrollmentId(e.getEnrollmentId());
            if (fg != null) {
                total += fg.getFinalScore();
                count++;
            }
        }
        return count == 0 ? 0.0 : total / count;
    }

    public List<Map<String, Object>> getDetailedGrades(int sectionId) {
        List<Map<String, Object>> out = new java.util.ArrayList<>();
        List<Enrollment> enrollments = enrollmentDAO.listBySection(sectionId);
        Map<String, Double> scheme = getGradingScheme(sectionId);

        for (Enrollment e : enrollments) {
            Map<String, Object> row = new HashMap<>();
            row.put("enrollmentId", e.getEnrollmentId());
            row.put("studentName", authDAO.findById(e.getStudentId()).getUsername());
            row.put("rollNo", studentDAO.getRollNo(e.getStudentId()));

            Map<String, Double> grades = getEnrollmentGrades(e.getEnrollmentId());
            for (String comp : scheme.keySet()) {
                row.put(comp, grades.getOrDefault(comp, 0.0));
            }
            edu.univ.erp.domain.FinalGrade fg = finalGradeDAO.findByEnrollmentId(e.getEnrollmentId());
            row.put("final", fg != null ? fg.getFinalScore() : 0.0);
            row.put("letter", fg != null ? fg.getLetterGrade() : "N/A");
            out.add(row);
        }
        return out;
    }
}
