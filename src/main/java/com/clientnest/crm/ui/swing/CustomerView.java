package com.clientnest.crm.ui.swing;

import com.clientnest.crm.Services;
import com.clientnest.crm.model.ConsumptionReport;
import com.clientnest.crm.model.Customer;
import com.clientnest.crm.model.Product;
import com.clientnest.crm.service.Session;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;

/** Customer dashboard: own profile, own purchases, feedback form and password change. */
final class CustomerView extends JTabbedPane {
    private final Services s;
    private final Session session;
    private final JPanel profile = new JPanel(new BorderLayout(12, 12));

    CustomerView(Services s, Session session) {
        this.s = s;
        this.session = session;
        UiKit.styleTabs(this);
        profile.setOpaque(false);
        addTab("  My profile & purchases  ", UiKit.page(profile));
        addTab("  Send feedback  ", UiKit.page(feedbackTab()));
        addTab("  Change password  ", UiKit.page(passwordTab()));
        refresh();
    }

    private void refresh() {
        UiKit.run(this, () -> {
            Customer c = s.customers.myProfile(session);
            ConsumptionReport rep = s.customers.myConsumption(session);
            profile.removeAll();
            profile.add(UiKit.details(new String[][] {
                    {"Customer ID", String.valueOf(c.getCustomerId())},
                    {"Name", c.getName()},
                    {"Contact", c.getContact()},
                    {"Address", c.getAddress()},
                    {"Credit grade", String.valueOf(c.getCredit())},
                    {"Employee in charge", c.getOwnerName()}}), BorderLayout.NORTH);
            profile.add(AdminView.consumptionPanel(rep), BorderLayout.CENTER);
            profile.revalidate();
            profile.repaint();
        });
    }

    private JComponent feedbackTab() {
        JPanel card = UiKit.card();
        card.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.insets = new Insets(6, 0, 6, 0);
        JComboBox<Object> product = new JComboBox<>();
        product.addItem("General (no specific product)");
        UiKit.run(this, () -> {
            List<Product> all = s.products.listProducts(session);
            for (Product p : all) product.addItem(p);
        });
        JTextArea text = new JTextArea(7, 50);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setFont(UiKit.BASE);
        card.add(UiKit.label("Product", UiKit.BOLD, UiKit.TEXT), g);
        card.add(product, g);
        card.add(UiKit.label("Your feedback or complaint (5–500 characters)", UiKit.BOLD, UiKit.TEXT), g);
        card.add(new JScrollPane(text), g);
        JButton send = UiKit.primary("Send feedback");
        send.addActionListener(e -> {
            Object o = product.getSelectedItem();
            Integer pid = o instanceof Product ? ((Product) o).getProductId() : null;
            final int[] id = new int[1];
            if (UiKit.run(this, () -> id[0] = s.customers.submitFeedback(session, pid, text.getText()))) {
                text.setText("");
                UiKit.info(this, "Thank you! Feedback #" + id[0] + " was sent to the company.");
            }
        });
        g.fill = GridBagConstraints.NONE;
        card.add(send, g);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(card, BorderLayout.NORTH);
        return wrap;
    }

    private JComponent passwordTab() {
        JPanel card = UiKit.card();
        card.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(5, 0, 5, 0);
        JPasswordField old = new JPasswordField(22);
        JPasswordField pw = new JPasswordField(22);
        JPasswordField again = new JPasswordField(22);
        card.add(UiKit.label("Current password", UiKit.BOLD, UiKit.TEXT), g);
        card.add(old, g);
        card.add(UiKit.label("New password (6+ characters, a letter and a digit)", UiKit.BOLD, UiKit.TEXT), g);
        card.add(pw, g);
        card.add(UiKit.label("Repeat new password", UiKit.BOLD, UiKit.TEXT), g);
        card.add(again, g);
        JButton change = UiKit.primary("Change password");
        change.addActionListener(e -> {
            if (UiKit.run(this, () -> s.auth.changePassword(session, new String(old.getPassword()), new String(pw.getPassword()),
                    new String(again.getPassword())))) {
                old.setText("");
                pw.setText("");
                again.setText("");
                UiKit.info(this, "Password changed.");
            }
        });
        g.insets = new Insets(14, 0, 0, 0);
        card.add(change, g);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(card, BorderLayout.WEST);
        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        outer.add(wrap, BorderLayout.NORTH);
        return outer;
    }
}
