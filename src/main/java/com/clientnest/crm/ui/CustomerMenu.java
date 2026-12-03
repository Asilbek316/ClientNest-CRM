package com.clientnest.crm.ui;

import com.clientnest.crm.model.Customer;
import com.clientnest.crm.model.Product;
import com.clientnest.crm.service.AuthService;
import com.clientnest.crm.service.CustomerService;
import com.clientnest.crm.service.ProductService;
import com.clientnest.crm.service.Session;

/** Customer: own information, consumption, feedback and password. */
public class CustomerMenu extends RoleMenu {
    private final CustomerService customers;
    private final ProductService products;
    private final AuthService auth;

    public CustomerMenu(ConsoleIO io, Session session, CustomerService customers, ProductService products, AuthService auth) {
        super(io, session);
        this.customers = customers;
        this.products = products;
        this.auth = auth;
    }

    @Override protected String title() { return "Customer"; }

    @Override
    protected String[] options() {
        return new String[] {"View my basic information", "View my consumption information", "Submit service feedback", "Change password"};
    }

    @Override
    protected void handle(int choice) {
        switch (choice) {
            case 1: profile(); break;
            case 2:
                io.title("My consumption information");
                AdminMenu.printConsumption(io, customers.myConsumption(session));
                break;
            case 3: feedback(); break;
            case 4: changePassword(); break;
            default: break;
        }
    }

    private void profile() {
        io.title("My basic information");
        Customer c = customers.myProfile(session);
        io.println("Customer ID   : " + c.getCustomerId());
        io.println("Name          : " + c.getName());
        io.println("Phone         : " + c.getPhone());
        io.println("E-mail        : " + (c.getEmail() == null ? "-" : c.getEmail()));
        io.println("Address       : " + c.getAddress());
        io.println("Credit rating : " + c.getCreditRating());
        io.println("Contact person: " + (c.getContactName() == null ? "-" : c.getContactName()));
    }

    private void feedback() {
        io.title("Submit service feedback");
        io.println("Products:");
        for (Product p : products.listProducts(session)) io.println("  " + p.getProductId() + " - " + p.getProductName());
        Integer productId = io.optionalNumber("Product ID (empty = general service)");
        String text = io.line("Your feedback (5-500 characters)");
        int id = customers.submitFeedback(session, productId, text);
        io.ok("Thank you. Feedback #" + id + " was submitted and is pending.");
    }

    private void changePassword() {
        io.title("Change password");
        String old = io.password("Current password");
        String neu = io.password("New password (6+ chars, letter and digit)");
        String again = io.password("Repeat new password");
        auth.changePassword(session, old, neu, again);
        io.ok("Password changed.");
    }
}
