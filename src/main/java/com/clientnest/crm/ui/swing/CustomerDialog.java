package com.clientnest.crm.ui.swing;

import com.clientnest.crm.Services;
import com.clientnest.crm.model.Customer;
import com.clientnest.crm.model.Employee;
import com.clientnest.crm.model.Product;
import com.clientnest.crm.service.Session;
import com.clientnest.crm.service.ValidationException;
import com.clientnest.crm.service.Validator;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/** Form to add a new customer (customer == null) or modify an existing one. All checks are done by CustomerService. */
final class CustomerDialog extends JDialog {
    private final Services s;
    private final Session session;
    private final Customer editing;
    private int savedId;

    private final JTextField name = new JTextField(26);
    private final JTextField contact = new JTextField(26);
    private final JTextField address = new JTextField(26);
    private final JComboBox<String> credit = new JComboBox<>(new String[] {"A", "B", "C", "D", "E"});
    private final List<JCheckBox> productBoxes = new ArrayList<>();
    private final List<Product> products;
    private final JTextField time = new JTextField(26);
    private final JComboBox<Object> owner = new JComboBox<>();
    private final JTextField amount = new JTextField(26);
    private final JPasswordField password = new JPasswordField(26);

    CustomerDialog(Component parent, Services s, Session session, Customer editing) {
        super(SwingUtilities.getWindowAncestor(parent), editing == null ? "Add customer" : "Modify customer #" + editing.getCustomerId(),
                java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        this.s = s;
        this.session = session;
        this.editing = editing;
        this.products = s.products.listProducts(session);

        owner.addItem("— none —");
        List<Employee> staff = s.employeeDao.findAll();
        for (Employee e : staff) owner.addItem(e);

        Set<Integer> chosen = new HashSet<>();
        if (editing != null) {
            name.setText(editing.getName());
            contact.setText(editing.getContact());
            address.setText(editing.getAddress());
            credit.setSelectedItem(String.valueOf(editing.getCredit()));
            chosen.addAll(editing.productIdList());
            time.setText(UiKit.time(editing.getConsumptionTime()));
            for (Employee e : staff)
                if (editing.getOwnerEmployeeId() != null && e.getEmployeeId() == editing.getOwnerEmployeeId()) owner.setSelectedItem(e);
            amount.setText(editing.getConsumptionAmount() == null ? "0" : editing.getConsumptionAmount().toPlainString());
        } else {
            credit.setSelectedItem("C");
            amount.setText("0");
        }
        JPanel productGrid = new JPanel(new GridLayout(0, 2, 6, 2));
        productGrid.setOpaque(false);
        for (Product p : products) {
            JCheckBox b = new JCheckBox("#" + p.getProductId() + " " + p.getProductName() + " (" + p.getProductType() + ")",
                    chosen.contains(p.getProductId()));
            b.setOpaque(false);
            productBoxes.add(b);
            productGrid.add(b);
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UiKit.CARD);
        form.setBorder(new EmptyBorder(18, 22, 10, 22));
        int y = 0;
        y = field(form, y, "Name *", name);
        y = field(form, y, "Contact (phone or e-mail) *", contact);
        y = field(form, y, "Address *", address);
        y = field(form, y, "Credit grade", credit);
        y = field(form, y, "Purchased products", productGrid);
        y = field(form, y, "Latest purchase (yyyy-MM-dd HH:mm)", time);
        y = field(form, y, "Employee in charge", owner);
        y = field(form, y, "Accumulated amount", amount);
        if (editing == null) field(form, y, "Initial password *", password);

        JButton save = UiKit.primary(editing == null ? "Add customer" : "Save changes");
        JButton cancel = UiKit.secondary("Cancel");
        save.addActionListener(e -> save());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = UiKit.row(save, cancel);
        buttons.setBorder(new EmptyBorder(8, 18, 14, 18));
        buttons.setOpaque(true);
        buttons.setBackground(UiKit.CARD);

        JPanel content = new JPanel(new BorderLayout());
        content.add(new JScrollPane(form), BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        if (editing == null) {
            JLabel note = UiKit.label("  Password: at least 6 characters with a letter and a digit.", UiKit.BASE, UiKit.MUTED);
            content.add(note, BorderLayout.NORTH);
        }
        setContentPane(content);
        getRootPane().setDefaultButton(save);
        pack();
        setSize(Math.max(getWidth(), 720), Math.min(getHeight() + 20, 720));
        setLocationRelativeTo(parent instanceof Window ? parent : SwingUtilities.getWindowAncestor(parent));
    }

    private static int field(JPanel form, int y, String caption, JComponent input) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = y;
        g.insets = new Insets(6, 0, 6, 14);
        g.anchor = GridBagConstraints.NORTHWEST;
        form.add(UiKit.label(caption, UiKit.BOLD, UiKit.TEXT), g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        input.setFont(UiKit.BASE);
        form.add(input, g);
        return y + 1;
    }

    int savedId() { return savedId; }

    private void save() {
        Customer c = new Customer();
        boolean ok = UiKit.run(this, () -> {
            c.setName(name.getText());
            c.setContact(contact.getText());
            c.setAddress(address.getText());
            c.setCredit(((String) credit.getSelectedItem()).charAt(0));
            StringBuilder ids = new StringBuilder();
            for (int i = 0; i < productBoxes.size(); i++)
                if (productBoxes.get(i).isSelected()) ids.append(ids.length() == 0 ? "" : ",").append(products.get(i).getProductId());
            c.setProductIds(ids.toString());
            c.setConsumptionTime(parseTime(time.getText().trim()));
            Object o = owner.getSelectedItem();
            c.setOwnerEmployeeId(o instanceof Employee ? ((Employee) o).getEmployeeId() : null);
            c.setConsumptionAmount(Validator.amount(amount.getText().trim(), "Accumulated amount"));
            if (editing == null) {
                savedId = s.customers.addCustomer(session, c, new String(password.getPassword()));
            } else {
                c.setCustomerId(editing.getCustomerId());
                s.customers.updateCustomer(session, c);
                savedId = editing.getCustomerId();
            }
        });
        if (ok) dispose();
    }

    private static LocalDateTime parseTime(String text) {
        if (text.isEmpty()) return null;
        try {
            return LocalDateTime.parse(text, UiKit.TIME);
        } catch (DateTimeParseException e) {
            throw new ValidationException("Latest purchase must look like 2025-11-20 14:30.");
        }
    }
}
