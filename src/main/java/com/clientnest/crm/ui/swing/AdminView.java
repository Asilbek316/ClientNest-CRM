package com.clientnest.crm.ui.swing;

import com.clientnest.crm.Services;
import com.clientnest.crm.model.ConsumptionReport;
import com.clientnest.crm.model.Customer;
import com.clientnest.crm.model.EmployeePerformance;
import com.clientnest.crm.model.Product;
import com.clientnest.crm.service.PerformanceService;
import com.clientnest.crm.service.Session;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Administrator dashboard: overview, customers (add / modify / delete / query / purchases), products, performance. */
final class AdminView extends JTabbedPane {
    private final Services s;
    private final Session session;

    private final UiKit.ListModel<Customer> customerModel = new UiKit.ListModel<>(
            new String[] {"ID", "Name", "Contact", "Address", "Credit", "Products", "Last purchase", "Employee", "Amount"},
            Arrays.<Function<Customer, Object>>asList(Customer::getCustomerId, Customer::getName, Customer::getContact,
                    Customer::getAddress, c -> String.valueOf(c.getCredit()), Customer::getProductIds,
                    c -> UiKit.time(c.getConsumptionTime()), c -> c.getOwnerName() == null ? "" : c.getOwnerName(),
                    c -> UiKit.money(c.getConsumptionAmount())));
    private final UiKit.ListModel<Product> productModel = new UiKit.ListModel<>(
            new String[] {"ID", "Product", "Type", "Production date", "Price"},
            Arrays.<Function<Product, Object>>asList(Product::getProductId, Product::getProductName, Product::getProductType,
                    p -> UiKit.date(p.getProductionDate()), p -> UiKit.money(p.getPrice())));
    private final UiKit.ListModel<EmployeePerformance> perfModel = new UiKit.ListModel<>(
            new String[] {"Rank", "Employee", "Department", "Customers", "Sales", "Plans done", "On plan", "Profit achieved / planned"},
            Arrays.<Function<EmployeePerformance, Object>>asList(EmployeePerformance::getRank, EmployeePerformance::getEmployeeName,
                    EmployeePerformance::getDepartment, EmployeePerformance::getCustomerCount, p -> UiKit.money(p.getSalesAmount()),
                    p -> p.getPlansDone() + "/" + p.getPlanCount() + " (" + p.getCompletionRate() + "%)",
                    p -> p.getOnPlanRate() + "%",
                    p -> UiKit.money(p.getAchievedProfit()) + " / " + UiKit.money(p.getPlannedProfit())));

    private final JTextField customerSearch = new JTextField(24);
    private final JTable customerTable = UiKit.table(customerModel);
    private final JPanel overview = new JPanel(new BorderLayout(12, 12));

    AdminView(Services s, Session session) {
        this.s = s;
        this.session = session;
        UiKit.styleTabs(this);
        addTab("  Overview  ", UiKit.page(overview));
        addTab("  Customers  ", UiKit.page(customersTab()));
        addTab("  Products  ", UiKit.page(productsTab()));
        addTab("  Employee performance  ", UiKit.page(performanceTab()));
        addChangeListener(e -> refreshAll());
        refreshAll();
    }

    private void refreshAll() {
        UiKit.run(this, () -> {
            customerModel.setRows(s.customers.searchCustomers(session, customerSearch.getText().trim()));
            perfModel.setRows(s.performance.report(session));
            if (productModel.getRowCount() == 0) productModel.setRows(s.products.listProducts(session));
            buildOverview();
        });
    }

    // ------------------------------------------------------------------ overview

    private void buildOverview() {
        overview.removeAll();
        overview.setOpaque(false);
        List<Customer> all = s.customers.searchCustomers(session, "");
        List<EmployeePerformance> perf = perfModel.rows();
        BigDecimal[] t = PerformanceService.totals(perf);
        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        stats.add(UiKit.stat(String.valueOf(all.size()), "Customers", UiKit.PRIMARY));
        stats.add(UiKit.stat(String.valueOf(perf.size()), "Employees", UiKit.PRIMARY));
        stats.add(UiKit.stat(UiKit.money(t[0]), "Total sales", UiKit.OK));
        stats.add(UiKit.stat(UiKit.money(t[2]), "Profit achieved of " + UiKit.money(t[1]), UiKit.ACCENT));
        overview.add(stats, BorderLayout.NORTH);

        JPanel lower = new JPanel(new GridLayout(1, 2, 12, 0));
        lower.setOpaque(false);
        lower.add(new BarChart("Sales by employee", perf));
        JPanel credit = new JPanel(new BorderLayout());
        credit.setOpaque(false);
        int[] grades = new int[5];
        for (Customer c : all) if (c.getCredit() >= 'A' && c.getCredit() <= 'E') grades[c.getCredit() - 'A']++;
        credit.add(new CreditChart(grades), BorderLayout.CENTER);
        lower.add(credit);
        overview.add(lower, BorderLayout.CENTER);
        overview.revalidate();
        overview.repaint();
    }

    // ------------------------------------------------------------------ customers

    private JComponent customersTab() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setOpaque(false);
        customerSearch.setFont(UiKit.BASE);
        customerSearch.setToolTipText("ID, name, contact or address");
        customerSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { search(); }
            @Override public void removeUpdate(DocumentEvent e) { search(); }
            @Override public void changedUpdate(DocumentEvent e) { search(); }
        });
        JButton add = UiKit.primary("+ Add customer");
        JButton edit = UiKit.secondary("Modify");
        JButton del = UiKit.danger("Delete");
        JButton bought = UiKit.secondary("Purchased products");
        add.addActionListener(e -> addCustomer());
        edit.addActionListener(e -> editCustomer());
        del.addActionListener(e -> deleteCustomer());
        bought.addActionListener(e -> purchased());
        customerTable.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) editCustomer(); }
        });
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(UiKit.row(new JLabel("Search:"), customerSearch), BorderLayout.WEST);
        top.add(UiKit.row(add, edit, del, bought), BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);
        p.add(UiKit.scroll(customerTable), BorderLayout.CENTER);
        p.add(UiKit.label("Tip: double-click a row to modify it. The search updates while you type.", UiKit.BASE, UiKit.MUTED), BorderLayout.SOUTH);
        return p;
    }

    private void search() {
        UiKit.run(this, () -> customerModel.setRows(s.customers.searchCustomers(session, customerSearch.getText().trim())));
    }

    private Customer selected() {
        int r = customerTable.getSelectedRow();
        if (r < 0) { UiKit.warn(this, "Select a customer in the table first."); return null; }
        return customerModel.get(customerTable.convertRowIndexToModel(r));
    }

    private void addCustomer() {
        CustomerDialog d = new CustomerDialog(this, s, session, null);
        d.setVisible(true);
        if (d.savedId() > 0) {
            refreshAll();
            UiKit.info(this, "Customer #" + d.savedId() + " added. The customer logs in with ID " + d.savedId() + ".");
        }
    }

    private void editCustomer() {
        Customer c = selected();
        if (c == null) return;
        final Customer[] fresh = new Customer[1];
        if (!UiKit.run(this, () -> fresh[0] = s.customers.getCustomer(session, c.getCustomerId()))) return;
        CustomerDialog d = new CustomerDialog(this, s, session, fresh[0]);
        d.setVisible(true);
        if (d.savedId() > 0) refreshAll();
    }

    private void deleteCustomer() {
        Customer c = selected();
        if (c == null) return;
        int r = JOptionPane.showConfirmDialog(this, "Delete customer #" + c.getCustomerId() + " " + c.getName() + "?\nThis cannot be undone.",
                "Delete customer", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r == JOptionPane.YES_OPTION && UiKit.run(this, () -> s.customers.deleteCustomer(session, c.getCustomerId()))) refreshAll();
    }

    private void purchased() {
        Customer c = selected();
        if (c == null) return;
        final ConsumptionReport[] rep = new ConsumptionReport[1];
        if (!UiKit.run(this, () -> rep[0] = s.customers.purchasedProducts(session, c.getCustomerId()))) return;
        JOptionPane.showMessageDialog(this, consumptionPanel(rep[0]), "Products purchased by " + c.getName(), JOptionPane.PLAIN_MESSAGE);
    }

    /** Products of a customer with totals by type; also used by the customer's own page. */
    static JComponent consumptionPanel(ConsumptionReport rep) {
        UiKit.ListModel<Product> m = new UiKit.ListModel<>(new String[] {"ID", "Product", "Type", "Price"},
                Arrays.<Function<Product, Object>>asList(Product::getProductId, Product::getProductName, Product::getProductType,
                        p -> UiKit.money(p.getPrice())));
        m.setRows(rep.getProducts());
        JTable t = UiKit.table(m);
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setOpaque(false);
        StringBuilder types = new StringBuilder();
        for (Map.Entry<String, Integer> e : rep.getProductsByType().entrySet())
            types.append(types.length() == 0 ? "" : ",  ").append(e.getKey()).append(": ").append(e.getValue());
        p.add(UiKit.details(new String[][] {
                {"Latest consumption", UiKit.time(rep.getConsumptionTime())},
                {"Accumulated amount", UiKit.money(rep.getConsumptionAmount())},
                {"Products by type", types.toString()}}), BorderLayout.NORTH);
        javax.swing.JScrollPane sc = UiKit.scroll(t);
        sc.setPreferredSize(new java.awt.Dimension(560, 200));
        p.add(sc, BorderLayout.CENTER);
        return p;
    }

    // ------------------------------------------------------------------ products and performance

    private JComponent productsTab() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setOpaque(false);
        JTextField q = new JTextField(24);
        JButton go = UiKit.primary("Search");
        Runnable doSearch = () -> UiKit.run(this, () -> productModel.setRows(s.products.searchProducts(session, q.getText().trim())));
        go.addActionListener(e -> doSearch.run());
        q.addActionListener(e -> doSearch.run());
        p.add(UiKit.row(new JLabel("Name, type or ID:"), q, go), BorderLayout.NORTH);
        p.add(UiKit.scroll(UiKit.table(productModel)), BorderLayout.CENTER);
        return p;
    }

    private JComponent performanceTab() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setOpaque(false);
        p.add(UiKit.scroll(UiKit.table(perfModel)), BorderLayout.CENTER);
        JLabel note = UiKit.label("Sales = accumulated consumption of the employee's customers. Ranking: sales, then plan completion rate.",
                UiKit.BASE, UiKit.MUTED);
        p.add(note, BorderLayout.SOUTH);
        return p;
    }

    /** Horizontal bar chart of sales per employee, drawn with Java 2D. */
    static final class BarChart extends JPanel {
        private final String title;
        private final List<EmployeePerformance> rows;

        BarChart(String title, List<EmployeePerformance> rows) {
            this.title = title;
            this.rows = rows;
            setBackground(Color.WHITE);
            setBorder(javax.swing.BorderFactory.createLineBorder(UiKit.LINE));
        }

        @Override protected void paintComponent(java.awt.Graphics g0) {
            super.paintComponent(g0);
            java.awt.Graphics2D g = (java.awt.Graphics2D) g0;
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.setFont(UiKit.BOLD);
            g.setColor(UiKit.TEXT);
            g.drawString(title, 16, 28);
            BigDecimal max = BigDecimal.ONE;
            for (EmployeePerformance p : rows) if (p.getSalesAmount().compareTo(max) > 0) max = p.getSalesAmount();
            int y = 50, labelW = 130, barMax = Math.max(40, getWidth() - labelW - 120);
            int h = rows.isEmpty() ? 0 : Math.min(34, (getHeight() - 70) / rows.size());
            for (EmployeePerformance p : rows) {
                int w = (int) (barMax * p.getSalesAmount().doubleValue() / max.doubleValue());
                g.setFont(UiKit.BASE);
                g.setColor(UiKit.TEXT);
                g.drawString(p.getEmployeeName(), 16, y + h / 2 + 5);
                g.setColor(p.getRank() == 1 ? UiKit.OK : UiKit.ACCENT);
                g.fillRoundRect(16 + labelW, y + 4, Math.max(w, 2), h - 8, 8, 8);
                g.setColor(UiKit.MUTED);
                g.drawString(UiKit.money(p.getSalesAmount()), 24 + labelW + w, y + h / 2 + 5);
                y += h;
            }
        }
    }

    /** Column chart: number of customers per credit grade A–E. */
    static final class CreditChart extends JPanel {
        private final int[] grades;

        CreditChart(int[] grades) {
            this.grades = grades;
            setBackground(Color.WHITE);
            setBorder(javax.swing.BorderFactory.createLineBorder(UiKit.LINE));
        }

        @Override protected void paintComponent(java.awt.Graphics g0) {
            super.paintComponent(g0);
            java.awt.Graphics2D g = (java.awt.Graphics2D) g0;
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.setFont(UiKit.BOLD);
            g.setColor(UiKit.TEXT);
            g.drawString("Customers by credit grade", 16, 28);
            int max = 1;
            for (int v : grades) max = Math.max(max, v);
            int base = getHeight() - 36, top = 56, colW = Math.max(20, (getWidth() - 60) / 5);
            Color[] colors = {UiKit.OK, new Color(0x58B368), new Color(0xF0B429), new Color(0xE67E22), UiKit.DANGER};
            for (int i = 0; i < 5; i++) {
                int x = 30 + i * colW, hgt = (base - top) * grades[i] / max;
                g.setColor(colors[i]);
                g.fillRoundRect(x + colW / 5, base - hgt, colW * 3 / 5, Math.max(hgt, 2), 8, 8);
                g.setColor(UiKit.TEXT);
                g.setFont(UiKit.BOLD);
                g.drawString(String.valueOf((char) ('A' + i)), x + colW / 2 - 4, base + 20);
                g.setFont(UiKit.BASE);
                g.drawString(String.valueOf(grades[i]), x + colW / 2 - 4, base - hgt - 6);
            }
        }
    }
}
