package com.clientnest.crm.ui.swing;

import com.clientnest.crm.Services;
import com.clientnest.crm.model.Employee;
import com.clientnest.crm.model.EmployeePerformance;
import com.clientnest.crm.model.PlanStatus;
import com.clientnest.crm.model.TaskPlan;
import com.clientnest.crm.service.Session;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.function.Function;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;

/** Employee dashboard: own profile, own performance and rank, own work plans with progress update. */
final class EmployeeView extends JTabbedPane {
    private final Services s;
    private final Session session;
    private final JPanel profile = new JPanel(new BorderLayout(12, 12));
    private final UiKit.ListModel<TaskPlan> plans = new UiKit.ListModel<>(
            new String[] {"Plan", "Customer", "Planned profit", "Planned date", "Status", "Done on time"},
            Arrays.<Function<TaskPlan, Object>>asList(TaskPlan::getPlanId, TaskPlan::getCustomerName,
                    p -> UiKit.money(p.getPlannedProfit()), p -> UiKit.date(p.getPlannedTime()),
                    p -> p.getImplementation().getLabel(), p -> p.isCompletedAsPlanned() ? "Yes" : "No"));
    private final JTable planTable = UiKit.table(plans);

    EmployeeView(Services s, Session session) {
        this.s = s;
        this.session = session;
        UiKit.styleTabs(this);
        profile.setOpaque(false);
        addTab("  My profile & performance  ", UiKit.page(profile));
        addTab("  My work plans  ", UiKit.page(plansTab()));
        refresh();
    }

    private void refresh() {
        UiKit.run(this, () -> {
            plans.setRows(s.employees.myPlans(session));
            Employee e = s.employees.myProfile(session);
            EmployeePerformance p = s.performance.myPerformance(session);
            profile.removeAll();
            JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
            stats.setOpaque(false);
            stats.add(UiKit.stat("#" + p.getRank() + " of " + s.performance.teamSize(), "Rank in the team", UiKit.PRIMARY));
            stats.add(UiKit.stat(UiKit.money(p.getSalesAmount()), "Sales of my customers", UiKit.OK));
            stats.add(UiKit.stat(p.getCompletionRate() + "%", "Plans completed (" + p.getPlansDone() + "/" + p.getPlanCount() + ")", UiKit.ACCENT));
            stats.add(UiKit.stat(p.getOnPlanRate() + "%", "Completed on time", UiKit.ACCENT));
            JPanel top = new JPanel(new BorderLayout(12, 12));
            top.setOpaque(false);
            top.add(stats, BorderLayout.NORTH);
            profile.add(top, BorderLayout.NORTH);
            top.add(UiKit.details(new String[][] {
                    {"Employee ID", String.valueOf(e.getEmployeeId())},
                    {"Name", e.getName()},
                    {"Department", e.getDepartment()},
                    {"Type", e.getEmployeeType() == null ? "" : e.getEmployeeType().name()},
                    {"Product", e.getProductName() == null ? "" : "#" + e.getProductId() + " " + e.getProductName()},
                    {"Salary", UiKit.money(e.getSalary())},
                    {"Customers in charge", String.valueOf(p.getCustomerCount())},
                    {"Profit achieved / planned", UiKit.money(p.getAchievedProfit()) + " / " + UiKit.money(p.getPlannedProfit())
                            + "  (" + p.getProfitRate() + "%)"}}), BorderLayout.CENTER);
            profile.revalidate();
            profile.repaint();
        });
    }

    private JComponent plansTab() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setOpaque(false);
        JComboBox<PlanStatus> status = new JComboBox<>(PlanStatus.values());
        status.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> l, Object v, int i, boolean sel, boolean f) {
                return super.getListCellRendererComponent(l, v instanceof PlanStatus ? ((PlanStatus) v).getLabel() : v, i, sel, f);
            }
        });
        status.setSelectedItem(PlanStatus.DONE);
        JButton update = UiKit.primary("Update progress");
        update.addActionListener(e -> {
            int r = planTable.getSelectedRow();
            if (r < 0) { UiKit.warn(this, "Select a plan in the table first."); return; }
            TaskPlan plan = plans.get(planTable.convertRowIndexToModel(r));
            PlanStatus st = (PlanStatus) status.getSelectedItem();
            final TaskPlan[] res = new TaskPlan[1];
            if (UiKit.run(this, () -> res[0] = s.employees.updatePlanProgress(session, plan.getPlanId(), st, LocalDate.now()))) {
                refresh();
                UiKit.info(this, "Plan #" + plan.getPlanId() + " is now " + st.getLabel()
                        + (st == PlanStatus.DONE ? (res[0].isCompletedAsPlanned() ? " — on time." : " — after the planned date.") : "."));
            }
        });
        p.add(UiKit.row(new JLabel("Selected plan → "), status, update), BorderLayout.NORTH);
        p.add(UiKit.scroll(planTable), BorderLayout.CENTER);
        p.add(UiKit.label("A plan marked Done on or before its planned date counts as completed on time.", UiKit.BASE, UiKit.MUTED),
                BorderLayout.SOUTH);
        return p;
    }
}
