package com.clientnest.crm.ui;

import com.clientnest.crm.dao.DataAccessException;
import com.clientnest.crm.service.AccessDeniedException;
import com.clientnest.crm.service.Session;
import com.clientnest.crm.service.ValidationException;

/**
 * Template for the three role menus: shows the options, reads a choice and runs it.
 * Business and database errors are caught here, so one failed action never ends the program.
 */
public abstract class RoleMenu {
    protected final ConsoleIO io;
    protected final Session session;

    protected RoleMenu(ConsoleIO io, Session session) {
        this.io = io;
        this.session = session;
    }

    protected abstract String title();

    /** Menu lines, index 0 is option 1. */
    protected abstract String[] options();

    /** Runs option 1..n. */
    protected abstract void handle(int choice);

    /** Shows the menu until the user logs out (0). Returns false when the session must end. */
    public final void run() {
        while (true) {
            io.title(title() + " - " + session.getUsername());
            String[] opts = options();
            for (int i = 0; i < opts.length; i++) io.println("  " + (i + 1) + ". " + opts[i]);
            io.println("  0. Log out");
            int choice = io.number("Choose", 0, opts.length);
            if (choice == 0) {
                io.ok("Logged out.");
                return;
            }
            try {
                handle(choice);
            } catch (ValidationException | AccessDeniedException e) {
                io.error(e.getMessage());
            } catch (DataAccessException e) {
                io.error("Database error: " + e.getMessage());
            }
            if (endSession()) return;
        }
    }

    /** Subclasses return true to leave the menu (e.g. after a failed unlock). */
    protected boolean endSession() { return false; }
}
