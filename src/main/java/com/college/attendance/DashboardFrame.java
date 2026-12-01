package com.college.attendance;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

class DashboardFrame extends JFrame {
    private final String adminUser;
    private final JPanel content = new JPanel(new BorderLayout(14, 14));
    private final Color navy = new Color(31, 83, 145);
    private final Color ink = new Color(37, 52, 72);
    private final Color muted = new Color(112, 126, 145);
    private final Color line = new Color(226, 232, 240);

    DashboardFrame(String adminUser) {
        this.adminUser = adminUser;
        setTitle("Student Attendance Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setSize(1220, 780);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(246, 248, 251));
        buildShell();
        showDashboard();
    }

    private void buildShell() {
        JPanel shell = new JPanel(new BorderLayout());
        shell.setBackground(new Color(246, 248, 251));
        JPanel sidebar = new JPanel();
        sidebar.setBackground(new Color(25, 48, 78));
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(new EmptyBorder(25, 15, 20, 15));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("  SA  Attendance");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 19));
        sidebar.add(logo); sidebar.add(Box.createVerticalStrut(38));
        addNav(sidebar, "Overview", this::showDashboard);
        addNav(sidebar, "Students", this::showStudents);
        addNav(sidebar, "Mark Attendance", this::showMarkAttendance);
        addNav(sidebar, "Attendance History", this::showHistory);
        addNav(sidebar, "Reports", this::showReports);
        sidebar.add(Box.createVerticalGlue());
        JLabel signed = new JLabel("Signed in: " + adminUser);
        signed.setForeground(new Color(190, 204, 222));
        signed.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sidebar.add(signed); sidebar.add(Box.createVerticalStrut(12));
        addNav(sidebar, "Sign out", () -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(new EmptyBorder(17, 25, 17, 25));
        JLabel app = new JLabel("STUDENT ATTENDANCE MANAGEMENT");
        app.setFont(new Font("Segoe UI", Font.BOLD, 13));
        app.setForeground(muted);
        JLabel date = new JLabel(LocalDate.now().toString());
        date.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        date.setForeground(muted);
        top.add(app, BorderLayout.WEST); top.add(date, BorderLayout.EAST);

        content.setOpaque(false);
        content.setBorder(new EmptyBorder(25, 28, 28, 28));
        shell.add(sidebar, BorderLayout.WEST);
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(new Color(246, 248, 251));
        main.add(top, BorderLayout.NORTH); main.add(content, BorderLayout.CENTER);
        shell.add(main, BorderLayout.CENTER);
        setContentPane(shell);
    }

    private void addNav(JPanel sidebar, String text, Runnable action) {

    JButton b = new JButton(text);

    b.setHorizontalAlignment(SwingConstants.LEFT);
    b.setFont(new Font("Segoe UI", Font.BOLD, 14));

    b.setForeground(Color.WHITE);
    b.setBackground(new Color(25, 48, 78));

    b.setOpaque(true);
    b.setContentAreaFilled(true);
    b.setBorderPainted(false);
    b.setFocusPainted(false);

    b.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 8));

    b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
    b.setAlignmentX(Component.LEFT_ALIGNMENT);

    b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

    b.addMouseListener(new java.awt.event.MouseAdapter() {

        @Override
        public void mouseEntered(java.awt.event.MouseEvent e) {
            b.setBackground(new Color(37, 99, 145));
            b.setForeground(Color.WHITE);
        }

        @Override
        public void mouseExited(java.awt.event.MouseEvent e) {
            b.setBackground(new Color(25, 48, 78));
            b.setForeground(Color.WHITE);
        }
    });

    b.addActionListener(e -> action.run());

    sidebar.add(b);
}

    private void page(String title, String subtitle, JComponent body) {
        content.removeAll();
        JPanel wrapper = new JPanel(new BorderLayout(0, 17));
        wrapper.setOpaque(false);
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel h = new JLabel(title); h.setFont(new Font("Segoe UI", Font.BOLD, 25)); h.setForeground(ink);
        JLabel s = new JLabel(subtitle); s.setFont(new Font("Segoe UI", Font.PLAIN, 13)); s.setForeground(muted);
        heading.add(h); heading.add(Box.createVerticalStrut(5)); heading.add(s);
        wrapper.add(heading, BorderLayout.NORTH);
        wrapper.add(body, BorderLayout.CENTER);
        content.add(wrapper, BorderLayout.CENTER);
        content.revalidate(); content.repaint();
    }private JPanel verticalPanel() {
      

      JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    private JPanel card() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(line),
            new EmptyBorder(18, 19, 18, 19)));
        return p;
    }

    private JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 15));
        l.setForeground(ink);
        return l;
    }

    private void showDashboard() {
        JPanel body = verticalPanel();
        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 14)); stats.setOpaque(false);
        try (Connection c = Database.getConnection()) {
            int students = scalar(c, "SELECT COUNT(*) FROM students");
            int present = scalar(c, "SELECT COUNT(*) FROM attendance WHERE attendance_date=? AND status='PRESENT'", LocalDate.now());
            int absent = scalar(c, "SELECT COUNT(*) FROM attendance WHERE attendance_date=? AND status='ABSENT'", LocalDate.now());
            int marked = present + absent;
            stats.add(statCard("Total students", String.valueOf(students), "Registered student records"));
            stats.add(statCard("Present today", String.valueOf(present), "Attendance marked present"));
            stats.add(statCard("Absent today", String.valueOf(absent), "Attendance marked absent"));
            stats.add(statCard("Not marked", String.valueOf(Math.max(0, students - marked)), "Awaiting attendance"));
        } catch (SQLException ex) { showError(ex); }
        body.add(stats);
        body.add(Box.createVerticalStrut(18));
        JPanel recent = card();
        recent.add(heading("Recent attendance entries"), BorderLayout.NORTH);
        JTable table = table(new String[]{"Date", "USN", "Student", "Department", "Status"});
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT a.attendance_date,s.usn,s.full_name,s.department,a.status FROM attendance a JOIN students s ON s.id=a.student_id ORDER BY a.attendance_date DESC,a.marked_at DESC LIMIT 10");
             ResultSet rs = ps.executeQuery()) {
            DefaultTableModel m = (DefaultTableModel) table.getModel();
            while (rs.next()) m.addRow(new Object[]{rs.getDate(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5)});
        } catch (SQLException ex) { showError(ex); }
        recent.add(new JScrollPane(table), BorderLayout.CENTER);
        body.add(recent);
        page("Overview", "A quick summary of student attendance for " + LocalDate.now(), body);
    }

    private JPanel statCard(String title, String value, String detail) {
        JPanel p = card();
        JPanel inner = new JPanel(); inner.setOpaque(false); inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title); t.setForeground(muted); t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JLabel v = new JLabel(value); v.setForeground(navy); v.setFont(new Font("Segoe UI", Font.BOLD, 30));
        JLabel d = new JLabel(detail); d.setForeground(muted); d.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        inner.add(t); inner.add(Box.createVerticalStrut(9)); inner.add(v); inner.add(Box.createVerticalStrut(4)); inner.add(d);
        p.add(inner); return p;
    }

    private void showStudents() {
        JPanel body = new JPanel(new BorderLayout(10, 12)); body.setOpaque(false);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); actions.setOpaque(false);
        JTextField search = new JTextField(20); JButton find = button("Search"); JButton add = button("Add student");
        JButton edit = button("Edit selected"); JButton delete = button("Delete selected");
        actions.add(new JLabel("Search name / USN:")); actions.add(search); actions.add(find); actions.add(add); actions.add(edit); actions.add(delete);
        JTable t = table(new String[]{"ID", "USN", "Full name", "Department", "Semester", "Email", "Phone"});
        Runnable load = () -> loadStudents(t, search.getText().trim());
        find.addActionListener(e -> load.run()); search.addActionListener(e -> load.run());
        add.addActionListener(e -> studentDialog(null, t));
        edit.addActionListener(e -> {
            int row = t.getSelectedRow(); if (row < 0) { warn("Select a student first."); return; }
            int id = Integer.parseInt(t.getValueAt(row, 0).toString());
            studentDialog(getStudent(id), t);
        });
        delete.addActionListener(e -> {
            int row = t.getSelectedRow(); if (row < 0) { warn("Select a student first."); return; }
            int id = Integer.parseInt(t.getValueAt(row, 0).toString());
            if (JOptionPane.showConfirmDialog(this, "Delete this student and their attendance records?", "Confirm delete", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM students WHERE id=?")) {
                    ps.setInt(1, id); ps.executeUpdate(); load.run();
                } catch (SQLException ex) { showError(ex); }
            }
        });
        body.add(actions, BorderLayout.NORTH); body.add(new JScrollPane(t), BorderLayout.CENTER);
        load.run();
        page("Student management", "Add, edit, search and maintain student information", body);
    }

    private void loadStudents(JTable t, String query) {
        DefaultTableModel m = (DefaultTableModel)t.getModel(); m.setRowCount(0);
        String sql = "SELECT id,usn,full_name,department,semester,email,phone FROM students WHERE usn LIKE ? OR full_name LIKE ? ORDER BY full_name";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + query + "%"); ps.setString(2, "%" + query + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) m.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3),rs.getString(4),rs.getInt(5),rs.getString(6),rs.getString(7)});
            }
        } catch (SQLException ex) { showError(ex); }
    }

    private Student getStudent(int id) {
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM students WHERE id=?")) {
            ps.setInt(1,id); try (ResultSet rs=ps.executeQuery()) {
                if (rs.next()) return new Student(rs.getInt("id"),rs.getString("usn"),rs.getString("full_name"),rs.getString("department"),rs.getInt("semester"),rs.getString("email"),rs.getString("phone"));
            }
        } catch (SQLException ex) { showError(ex); }
        return null;
    }

    private void studentDialog(Student s, JTable table) {
        JTextField usn = new JTextField(s == null ? "" : s.usn);
        JTextField name = new JTextField(s == null ? "" : s.name);
        JTextField dept = new JTextField(s == null ? "" : s.department);
        JTextField sem = new JTextField(s == null ? "" : String.valueOf(s.semester));
        JTextField email = new JTextField(s == null ? "" : nullToEmpty(s.email));
        JTextField phone = new JTextField(s == null ? "" : nullToEmpty(s.phone));
        JPanel form = new JPanel(new GridLayout(0,2,8,8));
        form.add(new JLabel("USN *")); form.add(usn); form.add(new JLabel("Full name *")); form.add(name);
        form.add(new JLabel("Department *")); form.add(dept); form.add(new JLabel("Semester (1-12) *")); form.add(sem);
        form.add(new JLabel("Email")); form.add(email); form.add(new JLabel("Phone")); form.add(phone);
        int result = JOptionPane.showConfirmDialog(this, form, s == null ? "Add student" : "Edit student", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        try {
            if (usn.getText().isBlank() || name.getText().isBlank() || dept.getText().isBlank()) throw new IllegalArgumentException("USN, name and department are required.");
            int semester = Integer.parseInt(sem.getText().trim());
            if (semester < 1 || semester > 12) throw new IllegalArgumentException("Semester must be between 1 and 12.");
            String sql = s == null
                ? "INSERT INTO students(usn,full_name,department,semester,email,phone) VALUES(?,?,?,?,?,?)"
                : "UPDATE students SET usn=?,full_name=?,department=?,semester=?,email=?,phone=? WHERE id=?";
            try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1,usn.getText().trim()); ps.setString(2,name.getText().trim()); ps.setString(3,dept.getText().trim());
                ps.setInt(4,semester); ps.setString(5,email.getText().trim()); ps.setString(6,phone.getText().trim());
                if (s != null) ps.setInt(7,s.id);
                ps.executeUpdate();
            }
            loadStudents(table, "");
        } catch (NumberFormatException ex) { warn("Enter a valid semester number."); }
          catch (IllegalArgumentException ex) { warn(ex.getMessage()); }
          catch (SQLException ex) { showError(ex); }
    }

    private void showMarkAttendance() {
        JPanel body = new JPanel(new BorderLayout(10,12)); body.setOpaque(false);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT)); top.setBackground(Color.WHITE);
        JTextField date = new JTextField(LocalDate.now().toString(), 11);
        JButton load = button("Load students"); JButton save = button("Save attendance");
        top.add(new JLabel("Date (YYYY-MM-DD):")); top.add(date); top.add(load); top.add(save);
        JTable t = table(new String[]{"Student ID","USN","Student name","Department","Status"});
        Runnable fill = () -> {
            try {
                LocalDate d = LocalDate.parse(date.getText().trim());
                DefaultTableModel m=(DefaultTableModel)t.getModel(); m.setRowCount(0);
                String sql="SELECT s.id,s.usn,s.full_name,s.department,COALESCE(a.status,'PRESENT') status FROM students s LEFT JOIN attendance a ON a.student_id=s.id AND a.attendance_date=? ORDER BY s.full_name";
                try(Connection c=Database.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
                    ps.setDate(1,Date.valueOf(d)); try(ResultSet rs=ps.executeQuery()) {
                        while(rs.next()) m.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3),rs.getString(4),rs.getString(5)});
                    }
                }
            } catch(DateTimeParseException ex) { warn("Enter date as YYYY-MM-DD."); }
              catch(SQLException ex) { showError(ex); }
        };
        load.addActionListener(e -> fill.run());
        save.addActionListener(e -> {
            try {
                LocalDate d=LocalDate.parse(date.getText().trim());
                String sql="INSERT INTO attendance(student_id,attendance_date,status) VALUES(?,?,?) ON DUPLICATE KEY UPDATE status=VALUES(status)";
                try(Connection c=Database.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
                    for(int i=0;i<t.getRowCount();i++) {
                        String status=String.valueOf(t.getValueAt(i,4));
                        if(!status.equals("PRESENT") && !status.equals("ABSENT")) throw new IllegalArgumentException("Status must be PRESENT or ABSENT.");
                        ps.setInt(1,Integer.parseInt(t.getValueAt(i,0).toString())); ps.setDate(2,Date.valueOf(d)); ps.setString(3,status); ps.addBatch();
                    }
                    ps.executeBatch();
                }
                JOptionPane.showMessageDialog(this,"Attendance saved for "+d+".");
                showDashboard();
            } catch(Exception ex) { showError(ex); }
        });
        body.add(top,BorderLayout.NORTH); body.add(new JScrollPane(t),BorderLayout.CENTER);
        fill.run();
        page("Mark attendance","Choose a date, then double-click a Status cell to switch PRESENT / ABSENT",body);
    }

    private void showHistory() {
        JPanel body=new JPanel(new BorderLayout(10,12)); body.setOpaque(false);
        JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT)); top.setBackground(Color.WHITE);
        JTextField date=new JTextField(LocalDate.now().toString(),11); JButton load=button("View records");
        top.add(new JLabel("Date (YYYY-MM-DD):")); top.add(date); top.add(load);
        JTable t=table(new String[]{"Date","USN","Student","Department","Semester","Status","Marked at"});
        Runnable fill=()->{
            try {
                LocalDate d=LocalDate.parse(date.getText().trim());
                DefaultTableModel m=(DefaultTableModel)t.getModel();m.setRowCount(0);
                try(Connection c=Database.getConnection();PreparedStatement ps=c.prepareStatement(
                    "SELECT a.attendance_date,s.usn,s.full_name,s.department,s.semester,a.status,a.marked_at FROM attendance a JOIN students s ON s.id=a.student_id WHERE a.attendance_date=? ORDER BY s.full_name")) {
                    ps.setDate(1,Date.valueOf(d));try(ResultSet rs=ps.executeQuery()){
                        while(rs.next())m.addRow(new Object[]{rs.getDate(1),rs.getString(2),rs.getString(3),rs.getString(4),rs.getInt(5),rs.getString(6),rs.getTimestamp(7)});
                    }
                }
            }catch(Exception ex){showError(ex);}
        };
        load.addActionListener(e->fill.run());body.add(top,BorderLayout.NORTH);body.add(new JScrollPane(t),BorderLayout.CENTER);fill.run();
        page("Attendance history","Review attendance entries for a selected date",body);
    }

    private void showReports() {

    JPanel body = new JPanel(new BorderLayout(10, 12));
    body.setOpaque(false);

    JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
    top.setBackground(Color.WHITE);

    JTextField from = new JTextField(
        LocalDate.now().withDayOfMonth(1).toString(), 11);

    JTextField to = new JTextField(
        LocalDate.now().toString(), 11);

    JButton generate = button("Generate report");
    JButton export = button("Export to Excel");

    top.add(new JLabel("From:"));
    top.add(from);

    top.add(new JLabel("To:"));
    top.add(to);

    top.add(generate);
    top.add(export);

    JTable t = table(new String[]{
        "USN", "Student", "Department",
        "Present", "Absent", "Total marked",
        "Attendance %"
    });

    Runnable fill = () -> {

        try {

            LocalDate f = LocalDate.parse(from.getText().trim());
            LocalDate end = LocalDate.parse(to.getText().trim());

            if (end.isBefore(f)) {
                throw new IllegalArgumentException(
                    "End date must be on or after start date.");
            }

            DefaultTableModel m =
                (DefaultTableModel) t.getModel();

            m.setRowCount(0);

            String sql =
                "SELECT s.usn,s.full_name,s.department," +
                "SUM(CASE WHEN a.status='PRESENT' THEN 1 ELSE 0 END) present," +
                "SUM(CASE WHEN a.status='ABSENT' THEN 1 ELSE 0 END) absent," +
                "COUNT(a.id) total " +
                "FROM students s " +
                "LEFT JOIN attendance a ON a.student_id=s.id " +
                "AND a.attendance_date BETWEEN ? AND ? " +
                "GROUP BY s.id,s.usn,s.full_name,s.department " +
                "ORDER BY s.full_name";

            try (Connection c = Database.getConnection();
                 PreparedStatement ps = c.prepareStatement(sql)) {

                ps.setDate(1, Date.valueOf(f));
                ps.setDate(2, Date.valueOf(end));

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        int present = rs.getInt("present");
                        int total = rs.getInt("total");

                        double pct = total == 0
                            ? 0.0
                            : present * 100.0 / total;

                        m.addRow(new Object[]{
                            rs.getString("usn"),
                            rs.getString("full_name"),
                            rs.getString("department"),
                            present,
                            rs.getInt("absent"),
                            total,
                            String.format("%.1f%%", pct)
                        });
                    }
                }
            }

        } catch (Exception ex) {
            showError(ex);
        }
    };

    generate.addActionListener(e -> fill.run());

    export.addActionListener(e -> {

        try {

            LocalDate f = LocalDate.parse(from.getText().trim());
            LocalDate end = LocalDate.parse(to.getText().trim());

            if (end.isBefore(f)) {
                warn("End date must be on or after start date.");
                return;
            }

            JFileChooser chooser = new JFileChooser();

            chooser.setDialogTitle("Save Excel Attendance Report");

            chooser.setSelectedFile(
                new java.io.File("Attendance_Report.xlsx"));

            int result = chooser.showSaveDialog(this);

            if (result == JFileChooser.APPROVE_OPTION) {

                java.io.File file = chooser.getSelectedFile();

                String path = file.getAbsolutePath();

                if (!path.toLowerCase().endsWith(".xlsx")) {
                    path += ".xlsx";
                }

                try (Connection c = Database.getConnection()) {

                    ExcelExport.exportAttendance(
                        c, f, end, path);

                }

                JOptionPane.showMessageDialog(
                    this,
                    "Excel report exported successfully!\n" + path,
                    "Export Successful",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (Exception ex) {
            showError(ex);
        }
    });

    body.add(top, BorderLayout.NORTH);
    body.add(new JScrollPane(t), BorderLayout.CENTER);

    fill.run();

    page(
        "Attendance reports",
        "Generate attendance reports and export them to Excel",
        body
    );
}
    private JButton button(String text) {

    JButton btn = new JButton(text);

    btn.setFont(new Font("Segoe UI", Font.BOLD, 14));

    // Button colours
    btn.setForeground(Color.WHITE);
    btn.setBackground(new Color(37, 99, 235));

    // Force background and text visibility
    btn.setOpaque(true);
    btn.setContentAreaFilled(true);
    btn.setBorderPainted(false);
    btn.setFocusPainted(false);

    // Button size and spacing
    btn.setPreferredSize(new Dimension(160, 42));
    btn.setMinimumSize(new Dimension(120, 40));
    btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

    // Hover effect
    btn.addMouseListener(new java.awt.event.MouseAdapter() {

        @Override
        public void mouseEntered(java.awt.event.MouseEvent e) {
            btn.setBackground(new Color(29, 78, 216));
            btn.setForeground(Color.WHITE);
        }

        @Override
        public void mouseExited(java.awt.event.MouseEvent e) {
            btn.setBackground(new Color(37, 99, 235));
            btn.setForeground(Color.WHITE);
        }
    });

    return btn;
}
    private JTable table(String[] columns){
        DefaultTableModel model=new DefaultTableModel(columns,0){
            @Override public boolean isCellEditable(int row,int col){
                return columns.length==5 && columns[0].equals("Student ID") && col==4;
            }
        };
        JTable t=new JTable(model);t.setRowHeight(30);t.setFont(new Font("Segoe UI",Font.PLAIN,13));
        t.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,12));
        t.getTableHeader().setBackground(new Color(239,243,248));t.getTableHeader().setForeground(ink);
        t.setSelectionBackground(new Color(220,235,252));t.setGridColor(line);t.setFillsViewportHeight(true);
        if(columns.length==5 && columns[0].equals("Student ID")){
            JComboBox<String> combo=new JComboBox<>(new String[]{"PRESENT","ABSENT"});
            t.getColumnModel().getColumn(4).setCellEditor(new DefaultCellEditor(combo));
            t.getColumnModel().getColumn(0).setMinWidth(0);t.getColumnModel().getColumn(0).setMaxWidth(0);
        }
        return t;
    }

    
    private String nullToEmpty(String s){return s==null?"":s;}
    private void warn(String msg){JOptionPane.showMessageDialog(this,msg,"Check input",JOptionPane.WARNING_MESSAGE);}
    private void showError(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}
    private static class Student{
        int id,semester;String usn,name,department,email,phone;
        Student(int id,String usn,String name,String department,int semester,String email,String phone){
            this.id=id;this.usn=usn;this.name=name;this.department=department;this.semester=semester;this.email=email;this.phone=phone;
        }
    }
    private int scalar(Connection connection, String sql) throws SQLException {
    try (PreparedStatement ps = connection.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        if (rs.next()) {
            return rs.getInt(1);
        }

        return 0;
    }
}

private int scalar(Connection connection, String sql, LocalDate date)
        throws SQLException {

    try (PreparedStatement ps = connection.prepareStatement(sql)) {
        ps.setDate(1, Date.valueOf(date));

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }

            return 0;
        }
    }
}
}
