package com.clientnest.crm.ui.swing;

import com.clientnest.crm.Services;
import com.clientnest.crm.dao.ConnectionFactory;
import com.clientnest.crm.model.Role;
import com.clientnest.crm.service.Session;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;

/**
 * Window (Swing) version of ClientNest CRM. One frame with two screens (CardLayout):
 * the login screen and the dashboard of the logged-in role. It uses the same Services as the console version.
 */
public final class SwingApp {
    private final JFrame frame = new JFrame("ClientNest CRM");
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final JPanel dashboardHost = new JPanel(new BorderLayout());
    private Services services;
    private boolean forceDemo;

    // login screen controls
    private final JLabel sourceLabel = new JLabel();
    private final JTextField idField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JLabel idCaption = new JLabel("Username");
    private final JLabel hint = new JLabel();
    private Role role = Role.ADMIN;

    private SwingApp(boolean demo) { this.forceDemo = demo; }

    public static void start(boolean demo) {
        SwingUtilities.invokeLater(() -> {
            UiKit.installLookAndFeel();
            new SwingApp(demo).show();
        });
    }

    private void show() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(1080, 680));
        frame.setSize(1240, 760);
        frame.setLocationRelativeTo(null);
        root.add(loginScreen(), "login");
        root.add(dashboardHost, "dash");
        frame.setContentPane(root);
        frame.setVisible(true);
        connect();
    }

    /** Chooses the storage in the background: MySQL if it answers, otherwise demo data. */
    private void connect() {
        if (forceDemo) { useDemo(null); return; }
        sourceLabel.setText("Connecting to MySQL…");
        new SwingWorker<Services, Void>() {
            private String problem;
            @Override protected Services doInBackground() {
                try {
                    ConnectionFactory db = ConnectionFactory.fromProperties();
                    db.getConnection().close();
                    return Services.database(db);
                } catch (Exception e) {
                    problem = e.getMessage();
                    return null;
                }
            }
            @Override protected void done() {
                try {
                    Services s = get();
                    if (s != null) {
                        services = s;
                        sourceLabel.setText("● Connected to MySQL database clientnest_crm");
                        sourceLabel.setForeground(UiKit.OK);
                        updateHint();
                    } else {
                        useDemo(problem);
                    }
                } catch (Exception e) {
                    useDemo(e.getMessage());
                }
            }
        }.execute();
    }

    private void useDemo(String reason) {
        services = Services.demo();
        sourceLabel.setText(reason == null ? "● DEMO data (in memory, nothing is saved)"
                : "● MySQL not available — using DEMO data (nothing is saved)");
        sourceLabel.setToolTipText(reason);
        sourceLabel.setForeground(new Color(0xD68910));
        updateHint();
    }

    private void updateHint() {
        String demoLogins = role == Role.ADMIN ? "admin / admin123"
                : role == Role.EMPLOYEE ? "Employee ID 1 / liwei123  (also 2 aziza123, 3 chenjie123, 4 bobur123)"
                : "Customer ID 1 / zhang123  (also 2 dilnoza123 … 6 malika123)";
        hint.setText(services != null && services.demo ? "Demo login:  " + demoLogins
                : role == Role.ADMIN ? "Administrator login is set in db.properties" : "Test logins are listed in sql/seed.sql");
    }

    // ------------------------------------------------------------------ login screen

    private JComponent loginScreen() {
        JPanel bg = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, UiKit.PRIMARY, getWidth(), getHeight(), new Color(0x2E86DE)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        JPanel box = new JPanel(new GridBagLayout());
        box.setBackground(Color.WHITE);
        box.setBorder(new EmptyBorder(30, 40, 30, 40));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 0, 4, 0);

        box.add(UiKit.label("ClientNest CRM", UiKit.TITLE.deriveFont(30f), UiKit.PRIMARY), g);
        box.add(UiKit.label("Customer Management System", UiKit.BASE, UiKit.MUTED), g);
        g.insets = new Insets(18, 0, 6, 0);
        box.add(UiKit.label("Log in as", UiKit.BOLD, UiKit.TEXT), g);

        JPanel roles = new JPanel(new java.awt.GridLayout(1, 3, 8, 0));
        roles.setOpaque(false);
        ButtonGroup group = new ButtonGroup();
        Role[] rs = {Role.ADMIN, Role.EMPLOYEE, Role.CUSTOMER};
        String[] names = {"Administrator", "Employee", "Customer"};
        for (int i = 0; i < 3; i++) {
            final Role r = rs[i];
            JToggleButton b = new JToggleButton(names[i], i == 0);
            b.setFont(UiKit.BOLD);
            b.setFocusPainted(false);
            b.addActionListener(e -> {
                role = r;
                idCaption.setText(r == Role.ADMIN ? "Username" : r == Role.EMPLOYEE ? "Employee ID" : "Customer ID");
                updateHint();
                idField.requestFocus();
            });
            group.add(b);
            roles.add(b);
        }
        g.insets = new Insets(0, 0, 12, 0);
        box.add(roles, g);

        idCaption.setFont(UiKit.BOLD);
        g.insets = new Insets(4, 0, 2, 0);
        box.add(idCaption, g);
        idField.setFont(UiKit.BASE.deriveFont(16f));
        box.add(idField, g);
        box.add(UiKit.label("Password", UiKit.BOLD, UiKit.TEXT), g);
        passwordField.setFont(UiKit.BASE.deriveFont(16f));
        box.add(passwordField, g);

        JButton login = UiKit.primary("Log in");
        login.setPreferredSize(new Dimension(320, 42));
        login.addActionListener(e -> login());
        passwordField.addActionListener(e -> login());
        idField.addActionListener(e -> passwordField.requestFocus());
        g.insets = new Insets(16, 0, 8, 0);
        box.add(login, g);

        hint.setFont(UiKit.BASE.deriveFont(12.5f));
        hint.setForeground(UiKit.MUTED);
        g.insets = new Insets(2, 0, 2, 0);
        box.add(hint, g);
        sourceLabel.setFont(UiKit.BASE.deriveFont(12.5f));
        box.add(sourceLabel, g);

        bg.add(box);
        return bg;
    }

    private void login() {
        if (services == null) { UiKit.info(frame, "Still connecting, please wait a moment."); return; }
        final Session[] s = new Session[1];
        if (!UiKit.run(frame, () -> s[0] = services.auth.login(role, idField.getText().trim(), new String(passwordField.getPassword())))) {
            passwordField.setText("");
            return;
        }
        passwordField.setText("");
        openDashboard(s[0]);
    }

    // ------------------------------------------------------------------ dashboard

    private void openDashboard(Session session) {
        dashboardHost.removeAll();
        dashboardHost.add(header(session), BorderLayout.NORTH);
        JComponent body;
        switch (session.getRole()) {
            case ADMIN: body = new AdminView(services, session); break;
            case EMPLOYEE: body = new EmployeeView(services, session); break;
            default: body = new CustomerView(services, session); break;
        }
        dashboardHost.add(body, BorderLayout.CENTER);
        dashboardHost.revalidate();
        dashboardHost.repaint();
        cards.show(root, "dash");
        frame.setTitle("ClientNest CRM — " + session.getName() + (services.demo ? "  [DEMO]" : ""));
    }

    private JComponent header(Session session) {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(UiKit.PRIMARY);
        h.setBorder(new EmptyBorder(10, 18, 10, 14));
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        left.add(UiKit.label("ClientNest CRM", UiKit.TITLE, Color.WHITE));
        String roleName = session.getRole() == Role.ADMIN ? "Administrator" : session.getRole() == Role.EMPLOYEE ? "Employee" : "Customer";
        JLabel who = UiKit.label(session.getName() + "  ·  " + roleName, UiKit.BASE, new Color(0xD6E4F5));
        left.add(who);
        if (services.demo) {
            JLabel d = UiKit.label(" DEMO ", UiKit.BOLD, Color.WHITE);
            d.setOpaque(true);
            d.setBackground(new Color(0xD68910));
            left.add(d);
        }
        h.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        if (session.getRole() == Role.ADMIN) {
            JButton lock = UiKit.button("Lock screen", UiKit.PRIMARY_DARK);
            lock.addActionListener(e -> lockScreen(session));
            right.add(lock);
        }
        JButton out = UiKit.button("Log out", UiKit.PRIMARY_DARK);
        out.addActionListener(e -> logout());
        right.add(out);
        h.add(right, BorderLayout.EAST);
        return h;
    }

    /** Lock screen: the window is covered until the administrator's password is entered; 3 wrong tries log out. */
    private void lockScreen(Session session) {
        services.auth.lock(session);
        for (int attempt = 1; attempt <= 3; attempt++) {
            JPasswordField pf = new JPasswordField(16);
            JPanel p = new JPanel(new BorderLayout(6, 6));
            p.add(new JLabel("Screen is locked. Administrator password:"), BorderLayout.NORTH);
            p.add(pf, BorderLayout.CENTER);
            if (attempt > 1) p.add(UiKit.label("Wrong password. Attempt " + attempt + " of 3.", UiKit.BASE, UiKit.DANGER), BorderLayout.SOUTH);
            int r = JOptionPane.showConfirmDialog(frame, p, "Locked", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (r != JOptionPane.OK_OPTION) { attempt--; continue; }
            if (services.auth.unlock(session, new String(pf.getPassword()))) return;
        }
        UiKit.warn(frame, "Three wrong passwords. You have been logged out.");
        logout();
    }

    private void logout() {
        frame.setTitle("ClientNest CRM");
        idField.setText("");
        cards.show(root, "login");
        idField.requestFocus();
    }

    static void addTo(JPanel parent, JComponent c) { parent.add(c); parent.setBorder(BorderFactory.createEmptyBorder()); }
}
