/*
 * Calelestis Technologies | Global Security Operations System
 * Student / project owner: Shai Rashada-Parasram
 * Northeastern University | INFO 5100 Final Project
 */
// Place this source file in the shared com.calelestis Java package.
package com.calelestis;
// Use the nested domain classes and enums without the Model prefix.
import static com.calelestis.Model.*;
// Import Swing layout, color, font and component support.
import java.awt.*;
// Import AWT event types.
import java.awt.event.*;
// Use paths and file operations for local storage and reports.
import java.nio.file.*;
// Import collections, UUIDs, locale and utility classes.
import java.util.*;
// Resolve List to the Java collections interface rather than AWT List.
import java.util.List;
// Import the desktop UI components.
import javax.swing.*;
// Use a data model for table columns and rows.
import javax.swing.table.DefaultTableModel;
// Create padding around UI components.
import javax.swing.border.EmptyBorder;
/** Swing presentation layer. All changes go through Service. */
// Extend JFrame to implement the desktop presentation layer.
public final class App extends JFrame {
    // Define the navy, blue, background and text palette for the Swing application.
    static final Color NAVY=new Color(18,33,52), BLUE=new Color(24,91,153), BG=new Color(239,244,249), INK=new Color(28,43,59);
    // Keep the local snapshot storage helper.
    final Store store;
    // Hold the business-rule service for the current model.
    Service service;
    // Hold the account for the current signed-in session.
    Account user;
    // Remember whether offline test mode is active.
    final boolean offline;
    // Application entry point.
    public static void main(String[] args) {
        // Read the optional --offline command-line flag for fixture-based testing.
        boolean offline=Arrays.asList(args).contains("--offline");
        // Run Swing operations on the event dispatch thread.
        SwingUtilities.invokeLater(()-> {
            // Attempt the following operation; exceptions are handled by the matching catch or finally block.
            try {
                // Use the operating system’s native Swing appearance.
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                // Make the application window visible.
                new App(offline).setVisible(true);
            }
            // Handle Exception raised by the preceding operation.
            catch(Exception e) {
                // Display a Swing dialog with the exception message.
                JOptionPane.showMessageDialog(null,e.getMessage(),"Startup error",JOptionPane.ERROR_MESSAGE);
            }
        });
    }
    // Create the main window, load or seed the model, and open the login screen.
    App(boolean offline)throws Exception {
        // Initialize the parent JFrame with the application title.
        super("Calelestis Technologies | Global Security Operations");
        // Initialize this object’s offline field from the constructor argument.
        this.offline=offline;
        // Create the local snapshot storage helper at the chosen path.
        store=new Store(Path.of(System.getProperty("user.home"),".calelestis",offline?"offline.ser":"ecosystem.ser"));
        // Load the saved model from the local snapshot if available.
        Model m=store.load();
        // Handle the missing object or new-record case before proceeding.
        if(m==null) {
            // Generate a new demonstration model using the selected data mode.
            m=new Seed(offline).create();
            // Serialize the current model to its local snapshot.
            store.save(m);
        }
        // Construct a service that applies business rules to the selected model.
        service=new Service(m);
        // Exit the application when the main window closes.
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        // Set the initial window dimensions.
        setSize(1180,760);
        // Enforce a minimum window size so controls remain usable.
        setMinimumSize(new Dimension(950,620));
        // Center the window on the screen.
        setLocationRelativeTo(null);
        // Show the login screen and clear the signed-in user.
        loginPage();
    }
    // Persist the current model to local storage.
    void save() {
        // Attempt the following operation; exceptions are handled by the matching catch or finally block.
        try {
            // Serialize the current model to its local snapshot.
            store.save(service.model);
        }
        // Handle Exception raised by the preceding operation.
        catch(Exception e) {
            // Stop this operation and report Could not save changes: .
            throw new IllegalStateException("Could not save changes: "+e.getMessage(),e);
        }
    }
    // Execute a UI action and display any failure.
    void run(Runnable action) {
        // Attempt the following operation; exceptions are handled by the matching catch or finally block.
        try {
            // Invoke the supplied action callback.
            action.run();
        }
        // Handle Exception raised by the preceding operation.
        catch(Exception e) {
            // Display a Swing dialog with the exception message.
            JOptionPane.showMessageDialog(this,e.getMessage(),"Action unavailable",JOptionPane.WARNING_MESSAGE);
        }
    }
    // Create a consistently styled Swing panel.
    JPanel panel(LayoutManager layout) {
        // Create the p container using the selected layout manager.
        JPanel p=new JPanel(layout);
        // Set the component background to the specified application color.
        p.setBackground(BG);
        // Add an empty border to provide consistent internal spacing.
        p.setBorder(new EmptyBorder(16,18,16,18));
        // Return the constructed panel to the caller.
        return p;
    }
    // Build a label using the application typography.
    JLabel label(String text,int size) {
        // Create a label to display the specified text or value.
        JLabel l=new JLabel(text);
        // Set the typeface, font weight and size.
        l.setFont(new Font("SansSerif",Font.BOLD,size));
        // Set the component foreground or text color.
        l.setForeground(INK);
        // Return the label to the caller.
        return l;
    }
    // Build a button wired to an action.
    JButton button(String name,Runnable action) {
        // Create a button displaying the supplied action name.
        JButton b=new JButton(name);
        // Disable the default focus painting for the button.
        b.setFocusPainted(false);
        // Register the callback to run when the user activates or changes this control.
        b.addActionListener(e->run(action));
        // Return the button to the caller.
        return b;
    }
    // Lay out a row of action buttons.
    JPanel buttons(JButton... buttons) {
        // Create the p container using the selected layout manager.
        JPanel p=new JPanel(new FlowLayout(FlowLayout.LEFT,8,4));
        // Make this panel transparent so the parent background shows through.
        p.setOpaque(false);
        // Use an enhanced for loop to visit each JButton in the collection or enum values.
        for(JButton b:buttons)p.add(b);
        // Return the constructed panel to the caller.
        return p;
    }
    // Create a null-safe text input.
    JTextField field(String value) {
        // Return a text field, substituting an empty string for null input.
        return new JTextField(value==null?"":value,25);
    }
    // Arrange label/input pairs in a two-column form.
    JPanel form(Object... pairs) {
        // Create the p container using the selected layout manager.
        JPanel p=new JPanel(new GridBagLayout());
        // Create layout constraints for the two-column form.
        GridBagConstraints c=new GridBagConstraints();
        // Update c insets with the new value.
        c.insets=new Insets(5,5,5,5);
        // Update c fill with the new value.
        c.fill=GridBagConstraints.HORIZONTAL;
        // Repeat the loop using the integer index until the stated bound is reached.
        for(int i=0;i<pairs.length;i+=2) {
            // Place each label/input pair on its own row.
            c.gridy=i/2;
            // Place the label in the first grid column.
            c.gridx=0;
            // Keep the label column at its preferred width.
            c.weightx=0;
            // Append the child component to the parent panel.
            p.add(new JLabel(String.valueOf(pairs[i])),c);
            // Place the input in the second grid column.
            c.gridx=1;
            // Give the input column the available horizontal space.
            c.weightx=1;
            // Append the child component to the parent panel.
            p.add((Component)pairs[i+1],c);
        }
        // Return the constructed panel to the caller.
        return p;
    }
    // Display an OK/Cancel dialog and return whether OK was selected.
    boolean confirm(String title,JPanel content) {
        // Return true only when the user selects the affirmative dialog option.
        return JOptionPane.showConfirmDialog(this,content,title,JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION;
    }
    // Collect a text value from a modal dialog.
    String prompt(String title,String current) {
        // Show a text input dialog initialized with the current value.
        String s=JOptionPane.showInputDialog(this,title,current);
        // Reject invalid input or access: Action cancelled.
        if(s==null)throw new IllegalArgumentException("Action cancelled.");
        // Return the text value to the caller.
        return s;
    }
    // Ask for confirmation before a potentially destructive action.
    boolean yes(String q) {
        // Return true only when the user selects the affirmative dialog option.
        return JOptionPane.showConfirmDialog(this,q,"Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
    }
    // Construct the sign-in screen and clear the current session.
    void loginPage() {
        // Clear the signed-in account before showing the login screen.
        user=null;
        // Create the root container using the selected layout manager.
        JPanel root=panel(new GridBagLayout());
        // Create the box container using the selected layout manager.
        JPanel box=new JPanel();
        // Choose the layout manager that positions child components.
        box.setLayout(new BoxLayout(box,BoxLayout.Y_AXIS));
        // Add an empty border to provide consistent internal spacing.
        box.setBorder(new EmptyBorder(30,40,30,40));
        // Set the component background to the specified application color.
        box.setBackground(Color.WHITE);
        // Add the CALELESTIS TECHNOLOGIES label to the panel.
        box.add(label("CALELESTIS TECHNOLOGIES",26));
        // Add the Global Security Operations label to the panel.
        box.add(label("Global Security Operations",18));
        // Append the child component to the parent panel.
        box.add(Box.createVerticalStrut(20));
        // Create text input fields, prefilled from the record when editing.
        JTextField username=field("");
        // Create a masked password input field.
        JPasswordField password=new JPasswordField(25);
        // Append the child component to the parent panel.
        box.add(form("Username",username,"Password",password));
        // Create the Sign in action control(s) and connect the callback.
        JButton login=button("Sign in",()-> {
            // Authenticate the supplied username and password and obtain the corresponding account.
            user=service.login(username.getText(),password.getPassword());
            // Clear the password field after successful authentication.
            password.setText("");
            // Persist the latest application state.
            save();
            // Rebuild the authenticated workspace for the current role.
            workspace();
        });
        // Append the child component to the parent panel.
        box.add(login);
        // Allow Enter to activate the sign-in button.
        getRootPane().setDefaultButton(login);
        // Append the child component to the parent panel.
        box.add(Box.createVerticalStrut(12));
        // Append the child component to the parent panel.
        box.add(new JLabel("Academic demonstration environment"+(offline?" / OFFLINE FIXTURE":"")));
        // Append the child component to the parent panel.
        root.add(box);
        // Install the new screen as the main window content.
        setContentPane(root);
        // Ask Swing to recalculate the component layout.
        revalidate();
        // Request a redraw of the Swing window.
        repaint();
    }
    // Build the signed-in workspace with role-specific tabs.
    void workspace() {
        // Remove the login button as the default action after sign-in.
        getRootPane().setDefaultButton(null);
        // Create the root container using the selected layout manager.
        JPanel root=new JPanel(new BorderLayout());
        // Create the top container using the selected layout manager.
        JPanel top=new JPanel(new BorderLayout());
        // Set the component background to the specified application color.
        top.setBackground(NAVY);
        // Add an empty border to provide consistent internal spacing.
        top.setBorder(new EmptyBorder(14,20,14,20));
        // Create a label to display the specified text or value.
        JLabel brand=new JLabel("CALELESTIS  /  GLOBAL SECURITY OPERATIONS");
        // Set the component foreground or text color.
        brand.setForeground(Color.WHITE);
        // Set the typeface, font weight and size.
        brand.setFont(new Font("SansSerif",Font.BOLD,19));
        // Append the child component to the parent panel.
        top.add(brand,BorderLayout.WEST);
        // Create the Sign out action control(s) and connect the callback.
        top.add(button("Sign out",()-> {
            // Append an audit event recording signed out.
            service.audit(user,"Signed out");
            // Persist the latest application state.
            save();
            // Show the login screen and clear the signed-in user.
            loginPage();
        }),BorderLayout.EAST);
        // Append the child component to the parent panel.
        root.add(top,BorderLayout.NORTH);
        // Create a tabbed container for related screens.
        JTabbedPane tabs=new JTabbedPane();
        // Add the Overview screen as a separate tab.
        tabs.addTab("Overview",overview());
        // Add the Incidents screen as a separate tab.
        tabs.addTab("Incidents",incidents());
        // Add the Work requests screen as a separate tab.
        tabs.addTab("Work requests",requests());
        // Add the Reporting screen as a separate tab.
        tabs.addTab("Reporting",reporting());
        // Expose administration tabs only to administrative accounts.
        if(user.role.admin()) {
            // Add the Administration screen as a separate tab.
            tabs.addTab("Administration",administration());
            // Apply this branch only when the role condition is met (system admin).
            if(user.role==Role.SYSTEM_ADMIN) {
                // Add the Audit log screen as a separate tab.
                tabs.addTab("Audit log",audit());
                // Add the Configuration screen as a separate tab.
                tabs.addTab("Configuration",configuration());
            }
        }
        // Append the child component to the parent panel.
        root.add(tabs,BorderLayout.CENTER);
        // Create a label to display the specified text or value.
        JLabel footer=new JLabel("  Signed in: "+user.name+" | "+user.role+" | "+service.model.enterpriseName(user.enterpriseId)+" / "+service.model.orgName(user.orgId));
        // Add an empty border to provide consistent internal spacing.
        footer.setBorder(new EmptyBorder(7,5,7,5));
        // Append the child component to the parent panel.
        root.add(footer,BorderLayout.SOUTH);
        // Install the new screen as the main window content.
        setContentPane(root);
        // Ask Swing to recalculate the component layout.
        revalidate();
        // Request a redraw of the Swing window.
        repaint();
    }
    // Save changes, rebuild the workspace, and restore the selected tab.
    void refresh(int tab) {
        // Persist the latest application state.
        save();
        // Rebuild the authenticated workspace for the current role.
        workspace();
        // Restore the requested workspace tab after rebuilding the screen.
        ((JTabbedPane)((JPanel)getContentPane()).getComponent(1)).setSelectedIndex(tab);
    }
    // Build the dashboard from current model counts.
    JPanel overview() {
        // Create the p container using the selected layout manager.
        JPanel p=panel(new BorderLayout(10,12));
        // Create the heading container using the selected layout manager.
        JPanel heading=new JPanel(new GridLayout(2,1));
        // Make this panel transparent so the parent background shows through.
        heading.setOpaque(false);
        // Add the Welcome,  label to the panel.
        heading.add(label("Welcome, "+user.name,25));
        // Append the child component to the parent panel.
        heading.add(new JLabel(user.role+"  |  "+service.model.network.name));
        // Append the child component to the parent panel.
        p.add(heading,BorderLayout.NORTH);
        // Create the body container using the selected layout manager.
        JPanel body=new JPanel(new GridLayout(0,2,12,12));
        // Make this panel transparent so the parent background shows through.
        body.setOpaque(false);
        // Count only incidents that the current account is authorized to see.
        long total=service.model.incidents.stream().filter(i->service.visible(user,i)).count();
        // Count visible incidents that are both open and critical.
        long critical=service.model.incidents.stream().filter(i->service.visible(user,i)&&!i.closed&&i.severity()==Severity.CRITICAL).count();
        // Count visible work requests by status using Collection and Iterator.
        Map<Status,Integer> counts=service.report(user);
        // Display the Visible incidents dashboard metric.
        body.add(metric("Visible incidents",total));
        // Display the Critical open incidents dashboard metric.
        body.add(metric("Critical open incidents",critical));
        // Display the Open work requests dashboard metric.
        body.add(metric("Open work requests",counts.get(Status.OPEN)));
        // Display the Completed requests dashboard metric.
        body.add(metric("Completed requests",counts.get(Status.COMPLETED)));
        // Display the Enterprises dashboard metric.
        body.add(metric("Enterprises",service.model.network.enterprises.size()));
        // Display the Organizations dashboard metric.
        body.add(metric("Organizations",service.model.network.enterprises.stream().mapToInt(e->e.organizations.size()).sum()));
        // Append the child component to the parent panel.
        p.add(body,BorderLayout.CENTER);
        // Choose dashboard guidance appropriate to an administrator or specialist.
        String action=user.role.admin()?"Manage scoped users and organizational structure in Administration.":"Use Incidents to review assigned cases; Work requests to send or process role-specific tasks.";
        // Append the child component to the parent panel.
        p.add(new JLabel(action),BorderLayout.SOUTH);
        // Return the constructed panel to the caller.
        return p;
    }
    // Create one numerical dashboard card.
    JPanel metric(String title,long value) {
        // Create the p container using the selected layout manager.
        JPanel p=new JPanel(new BorderLayout());
        // Set the component background to the specified application color.
        p.setBackground(Color.WHITE);
        // Add an empty border to provide consistent internal spacing.
        p.setBorder(new EmptyBorder(18,20,18,20));
        // Add the computed label to the panel.
        p.add(label(title,16),BorderLayout.NORTH);
        // Create a label to display the specified text or value.
        JLabel v=label(String.valueOf(value),42);
        // Set the component foreground or text color.
        v.setForeground(BLUE);
        // Append the child component to the parent panel.
        p.add(v,BorderLayout.CENTER);
        // Return the constructed panel to the caller.
        return p;
    }
    // Create a sortable, read-only table.
    JTable table(String[] columns,List<Object[]> rows) {
        // Create a table model with the supplied columns and initially no rows.
        DefaultTableModel m=new DefaultTableModel(columns,0) {
            // Override Swing’s default table editing behavior for every row and column.
            @Override public boolean isCellEditable(int r,int c) {
                // Disallow direct edits to the table; changes go through validated forms.
                return false;
            }
        };
        // Use an enhanced for loop to visit each Object[] in the collection or enum values.
        for(Object[] row:rows)m.addRow(row);
        // Create a Swing table backed by the prepared data model.
        JTable t=new JTable(m);
        // Set table row height for readability.
        t.setRowHeight(27);
        // Enable sorting and filtering of table rows.
        t.setAutoCreateRowSorter(true);
        // Allow only one table row to be selected at a time.
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // Return the configured table to the caller.
        return t;
    }
    // Map a selected view row back to its underlying object.
    <T> T selected(JTable t,List<T> items) {
        // Reject invalid input or access: Select a row first.
        if(t.getSelectedRow()<0)throw new IllegalArgumentException("Select a row first.");
        // Convert the sorted/filtered view row to its model index and return the corresponding object.
        return items.get(t.convertRowIndexToModel(t.getSelectedRow()));
    }
    // Combine the table, search field and action controls.
    JPanel tablePane(String title,JTable t,JPanel controls) {
        // Create the p container using the selected layout manager.
        JPanel p=panel(new BorderLayout(8,8));
        // Create the top container using the selected layout manager.
        JPanel top=new JPanel(new BorderLayout());
        // Make this panel transparent so the parent background shows through.
        top.setOpaque(false);
        // Add the computed label to the panel.
        top.add(label(title,22),BorderLayout.NORTH);
        // Create text input fields, prefilled from the record when editing.
        JTextField search=field("");
        // Build the label and text field for searching the table.
        JPanel f=form("Search",search);
        // Make this panel transparent so the parent background shows through.
        f.setOpaque(false);
        // Append the child component to the parent panel.
        top.add(f,BorderLayout.SOUTH);
        // Listen to text changes so the table search updates immediately.
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            // Apply the current search text as a case-insensitive row filter.
            void update() {
                // Filter rows case-insensitively, quoting the search text to avoid treating it as a regular expression.
                ((javax.swing.table.TableRowSorter<?>)t.getRowSorter()).setRowFilter(RowFilter.regexFilter("(?i)"+java.util.regex.Pattern.quote(search.getText())));
            }
            // Refresh filtering when text is inserted.
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                // Reapply the current search filter.
                update();
            }
            // Refresh filtering when text is removed.
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                // Reapply the current search filter.
                update();
            }
            // Refresh filtering when document attributes change.
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                // Reapply the current search filter.
                update();
            }
        });
        // Append the child component to the parent panel.
        p.add(top,BorderLayout.NORTH);
        // Add a scrollable view so long content remains accessible.
        p.add(new JScrollPane(t),BorderLayout.CENTER);
        // Append the child component to the parent panel.
        p.add(controls,BorderLayout.SOUTH);
        // Return the constructed panel to the caller.
        return p;
    }
    // Show the incident register and permitted incident actions.
    JPanel incidents() {
        // Build a list of incidents visible to the current user.
        List<Incident> items=service.model.incidents.stream().filter(i->service.visible(user,i)).toList();
        // Initialize an empty, dynamically sized ArrayList for rows.
        List<Object[]> rows=new ArrayList<>();
        // Traverse the visible objects with an enhanced for loop and construct a display row for each one.
        for(Incident i:items)rows.add(new Object[]{i.id.substring(0,8),i.title,i.category,i.severity(),i.impact*i.likelihood,i.closed?"CLOSED":"OPEN"});
        // Create the table with the listed column headings and populated rows.
        JTable t=table(new String[]{"ID","Incident","Category","Severity","Risk score","Status"},rows);
        // Create the Details action control(s) and connect the callback.
        JPanel b=buttons(button("Details",()-> {
            // Retrieve the selected domain object from the table’s underlying list.
            Incident i=selected(t,items);
            // Show the selected incident description, full ID, creation time and risk inputs.
            showText(i.title,i.description+"\nFull ID: "+i.id+"\nCreated: "+i.created+"\nImpact: "+i.impact+" / Likelihood: "+i.likelihood);
        }));
        // Apply this branch only when the role condition is met (soc analyst).
        if(user.role==Role.SOC_ANALYST) {
            // Create the Report incident action control(s) and connect the callback.
            b.add(button("Report incident",()->editIncident(null)));
            // Create the Delete action control(s) and connect the callback.
            b.add(button("Delete",()-> {
                // Retrieve the selected domain object from the table’s underlying list.
                Incident i=selected(t,items);
                // Continue only if the user confirms Delete incident?.
                if(yes("Delete incident?")) {
                    // Remove an unlinked open incident owned by the user.
                    service.deleteIncident(user,i);
                    // Save changes and rebuild the workspace, returning to tab 1.
                    refresh(1);
                }
            }));
        }
        // Apply this branch only when the role condition is met (soc analyst, incident manager).
        if(user.role==Role.SOC_ANALYST||user.role==Role.INCIDENT_MANAGER)b.add(button("Edit",()->editIncident(selected(t,items))));
        // Apply this branch only when the role condition is met (compliance).
        if(user.role==Role.COMPLIANCE)b.add(button("Close case",()-> {
            // Close a case after the assigned compliance review and all requests are finished.
            service.close(user,selected(t,items));
            // Save changes and rebuild the workspace, returning to tab 1.
            refresh(1);
        }));
        // Apply this branch only when the role condition is met.
        if(!user.role.admin()&&Arrays.stream(RequestType.values()).anyMatch(x->x.from==user.role))b.add(button("Send work request",()->send(selected(t,items))));
        // Return the incident register panel with its table and action controls.
        return tablePane("Incident register",t,b);
    }
    // Display an incident create/edit form.
    void editIncident(Incident i) {
        // Create text input fields, prefilled from the record when editing.
        JTextField title=field(i==null?"":i.title),category=field(i==null?"Phishing":i.category);
        // Create a multi-line text area for details or notes.
        JTextArea desc=new JTextArea(i==null?"":i.description,4,25);
        // Wrap long text at the component width.
        desc.setLineWrap(true);
        // Create a bounded numeric spinner with the specified default, minimum, maximum and step.
        JSpinner impact=new JSpinner(new SpinnerNumberModel(i==null?3:i.impact,1,5,1)),likelihood=new JSpinner(new SpinnerNumberModel(i==null?3:i.likelihood,1,5,1));
        // Continue only if the user confirms Incident information.
        if(confirm("Incident information",form("Title",title,"Category",category,"Description",new JScrollPane(desc),"Impact (1-5)",impact,"Likelihood (1-5)",likelihood))) {
            // Create a new incident when the form has no existing record; otherwise use the edit branch.
            if(i==null)service.createIncident(user,title.getText(),category.getText(),desc.getText(),(int)impact.getValue(),(int)likelihood.getValue());
            // Handle the alternative when the previous condition is false.
            else service.updateIncident(user,i,title.getText(),category.getText(),desc.getText(),(int)impact.getValue(),(int)likelihood.getValue());
            // Save changes and rebuild the workspace, returning to tab 1.
            refresh(1);
        }
    }
    // Route a new request to an authorized recipient role.
    void send(Incident i) {
        // Create a dropdown for selecting types.
        JComboBox<RequestType> types=new JComboBox<>(Arrays.stream(RequestType.values()).filter(x->x.from==user.role).toArray(RequestType[]::new));
        // Create a dropdown for selecting recipients.
        JComboBox<Account> recipients=new JComboBox<>();
        // Define a reusable callback that rebuilds the dependent dropdown.
        Runnable populate=()-> {
            // Clear the dependent dropdown before repopulating it.
            recipients.removeAllItems();
            // Read the selected dropdown value and cast it to the expected model type.
            RequestType type=(RequestType)types.getSelectedItem();
            // Populate recipients with active accounts matching the selected request’s destination role.
            if(type!=null)for(Account a:service.model.accounts)if(a.active&&a.role==type.to)recipients.addItem(a);
        };
        // Register the callback to run when the user activates or changes this control.
        types.addActionListener(e->populate.run());
        // Populate the dependent dropdown using the current selection.
        populate.run();
        // Create a multi-line text area for details or notes.
        JTextArea notes=new JTextArea(4,25);
        // Wrap long text at the component width.
        notes.setLineWrap(true);
        // Continue only if the user confirms Send request for .
        if(confirm("Send request for "+i.title,form("Request type",types,"Recipient",recipients,"Notes",new JScrollPane(notes)))) {
            // Route a new request to an authorized recipient role.
            service.send(user,i,(Account)recipients.getSelectedItem(),(RequestType)types.getSelectedItem(),notes.getText());
            // Save changes and rebuild the workspace, returning to tab 2.
            refresh(2);
        }
    }
    // Show the scoped inbox/outbox and status actions.
    JPanel requests() {
        // Build the list of requests the current user is permitted to view.
        List<WorkRequest> items=service.model.requests.stream().filter(r->service.canView(user,r)).toList();
        // Initialize an empty, dynamically sized ArrayList for rows.
        List<Object[]> rows=new ArrayList<>();
        // Use an enhanced for loop to visit each WorkRequest in the collection or enum values.
        for(WorkRequest r:items) {
            // Resolve the sender and recipient IDs to account objects for display.
            Account a=service.model.account(r.senderId),b=service.model.account(r.recipientId);
            // Collect model values in the column order expected by the table.
            rows.add(new Object[]{r.id.substring(0,8),r.type,service.model.incident(r.incidentId).title,a.username,b.username,r.status});
        }
        // Create the table with the listed column headings and populated rows.
        JTable t=table(new String[]{"ID","Type","Incident","Sender","Recipient","Status"},rows);
        // Create the Details action control(s) and connect the callback.
        JPanel b=buttons(button("Details",()-> {
            // Retrieve the selected domain object from the table’s underlying list.
            WorkRequest r=selected(t,items);
            // Show the request’s full ID, timestamps and accumulated notes.
            showText(r.type.toString(),"ID: "+r.id+"\nCreated: "+r.created+"\nUpdated: "+r.updated+"\n\n"+r.notes);
        }));
        // Give specialist users a status update action; the service still validates each transition.
        if(!user.role.admin())b.add(button("Update status",()-> {
            // Retrieve the selected domain object from the table’s underlying list.
            WorkRequest r=selected(t,items);
            // Create a dropdown for selecting statuses.
            JComboBox<Status> statuses=new JComboBox<>(Status.values());
            // Create a multi-line text area for details or notes.
            JTextArea notes=new JTextArea(4,25);
            // Continue only if the user confirms Update work request.
            if(confirm("Update work request",form("New status",statuses,"Notes",new JScrollPane(notes)))) {
                // Enforce the permitted request lifecycle and record update notes.
                service.transition(user,r,(Status)statuses.getSelectedItem(),notes.getText());
                // Save changes and rebuild the workspace, returning to tab 2.
                refresh(2);
            }
        }));
        // Return the work request inbox and outbox panel with its table and action controls.
        return tablePane("Work request inbox and outbox",t,b);
    }
    // Display read-only details in a scrollable dialog.
    void showText(String title,String body) {
        // Create a multi-line text area for details or notes.
        JTextArea a=new JTextArea(body,14,55);
        // Make this text component read-only.
        a.setEditable(false);
        // Wrap long text at the component width.
        a.setLineWrap(true);
        // Wrap at word boundaries rather than in the middle of words.
        a.setWrapStyleWord(true);
        // Display a Swing dialog with the specified information or confirmation.
        JOptionPane.showMessageDialog(this,new JScrollPane(a),title,JOptionPane.INFORMATION_MESSAGE);
    }
    // Summarize visible requests and provide CSV export.
    JPanel reporting() {
        // Count visible work requests by status using Collection and Iterator.
        Map<Status,Integer> counts=service.report(user);
        // Create the p container using the selected layout manager.
        JPanel p=panel(new BorderLayout(10,10));
        // Add the Operational reporting / scoped to your role label to the panel.
        p.add(label("Operational reporting / scoped to your role",22),BorderLayout.NORTH);
        // Create the chart container using the selected layout manager.
        JPanel chart=new JPanel(new GridLayout(0,1,4,6));
        // Set the component background to the specified application color.
        chart.setBackground(Color.WHITE);
        // Add an empty border to provide consistent internal spacing.
        chart.setBorder(new EmptyBorder(20,20,20,20));
        // Scale the progress bars to the largest status count, with a minimum of one.
        int max=Math.max(1,counts.values().stream().mapToInt(Integer::intValue).max().orElse(1));
        // Use an enhanced for loop to visit each Status in the collection or enum values.
        for(Status s:Status.values()) {
            // Create a bar representing the count for one request status.
            JProgressBar bar=new JProgressBar(0,max);
            // Set the progress bar to the count for this status.
            bar.setValue(counts.get(s));
            // Display text on the progress bar.
            bar.setStringPainted(true);
            // Show the status label and count on the progress bar.
            bar.setString(s+"  /  "+counts.get(s));
            // Set the component foreground or text color.
            bar.setForeground(BLUE);
            // Append the child component to the parent panel.
            chart.add(bar);
        }
        // Restrict reporting to requests visible to the current account.
        List<WorkRequest> rs=service.model.requests.stream().filter(r->service.canView(user,r)).toList();
        // Count visible requests whose sender and recipient belong to different organizations.
        long crossOrg=rs.stream().filter(r->!Objects.equals(service.model.account(r.senderId).orgId,service.model.account(r.recipientId).orgId)).count();
        // Count visible requests whose sender and recipient belong to different enterprises.
        long crossEnt=rs.stream().filter(r->!Objects.equals(service.model.account(r.senderId).enterpriseId,service.model.account(r.recipientId).enterpriseId)).count();
        // Add the Cross-organization:  label to the panel.
        chart.add(label("Cross-organization: "+crossOrg+"   |   Cross-enterprise: "+crossEnt,17));
        // Append the child component to the parent panel.
        p.add(chart,BorderLayout.CENTER);
        // Create the Export summary CSV action control(s) and connect the callback.
        p.add(buttons(button("Export summary CSV",()-> {
            // Create a file chooser for selecting the CSV export destination.
            JFileChooser chooser=new JFileChooser();
            // Suggest the default CSV filename in the chooser.
            chooser.setSelectedFile(new java.io.File("calelestis-report.csv"));
            // Continue exporting only when the file chooser is approved.
            if(chooser.showSaveDialog(this)==JFileChooser.APPROVE_OPTION) {
                // Attempt the following operation; exceptions are handled by the matching catch or finally block.
                try {
                    // Convert the user-selected report file to a filesystem path.
                    Path dest=chooser.getSelectedFile().toPath();
                    // Continue only if the user confirms Overwrite report?.
                    if(Files.exists(dest)&&!yes("Overwrite report?"))return;
                    // Initialize the CSV text with its column header.
                    StringBuilder csv=new StringBuilder("Metric,Count\n");
                    // Append one CSV row per request status and its count.
                    counts.forEach((k,v)->csv.append(k).append(',').append(v).append('\n'));
                    // Append the cross-organization and cross-enterprise totals to the CSV.
                    csv.append("Cross organization,").append(crossOrg).append("\nCross enterprise,").append(crossEnt).append('\n');
                    // Write the generated CSV text to the selected file.
                    Files.writeString(dest,csv);
                    // Append an audit event recording exported summary report.
                    service.audit(user,"Exported summary report");
                    // Persist the latest application state.
                    save();
                    // Display a Swing dialog with the specified information or confirmation.
                    JOptionPane.showMessageDialog(this,"Report exported.");
                }
                // Handle Exception raised by the preceding operation.
                catch(Exception e) {
                    // Stop this operation and report the underlying error.
                    throw new IllegalStateException(e.getMessage());
                }
            }
        })),BorderLayout.SOUTH);
        // Return the constructed panel to the caller.
        return p;
    }
    // Build the administrative directory tabs.
    JPanel administration() {
        // Create the p container using the selected layout manager.
        JPanel p=panel(new BorderLayout());
        // Create a tabbed container for related screens.
        JTabbedPane sub=new JTabbedPane();
        // Add the Enterprises screen as a separate tab.
        sub.addTab("Enterprises",enterprises());
        // Add the Organizations screen as a separate tab.
        sub.addTab("Organizations",organizations());
        // Add the Accounts screen as a separate tab.
        sub.addTab("Accounts",accounts());
        // Append the child component to the parent panel.
        p.add(sub);
        // Return the constructed panel to the caller.
        return p;
    }
    // Return enterprises the signed-in administrator can manage.
    List<Enterprise> scopedEnterprises() {
        // Search or filter the collection using the stated predicate and return the resulting value or list.
        return service.model.network.enterprises.stream().filter(e->service.scope(user,e.id)).toList();
    }
    // Display the enterprise directory with allowed CRUD actions.
    JPanel enterprises() {
        // Retrieve only the enterprises within the current administrator’s scope.
        List<Enterprise> items=scopedEnterprises();
        // Initialize an empty, dynamically sized ArrayList for rows.
        List<Object[]> rows=new ArrayList<>();
        // Traverse the visible objects with an enhanced for loop and construct a display row for each one.
        for(Enterprise e:items)rows.add(new Object[]{e.id.substring(0,8),e.name,e.country,e.organizations.size()});
        // Create the table with the listed column headings and populated rows.
        JTable t=table(new String[]{"ID","Enterprise","Country","Organizations"},rows);
        // Create the Edit action control(s) and connect the callback.
        JPanel b=buttons(button("Edit",()-> {
            // Retrieve the selected domain object from the table’s underlying list.
            Enterprise e=selected(t,items);
            // Open the enterprise editing form for the selected record.
            editEnterprise(e);
        }));
        // Apply this branch only when the role condition is met (system admin).
        if(user.role==Role.SYSTEM_ADMIN) {
            // Create the Create action control(s) and connect the callback.
            b.add(button("Create",()->editEnterprise(null)));
            // Create the Delete action control(s) and connect the callback.
            b.add(button("Delete",()-> {
                // Retrieve the selected domain object from the table’s underlying list.
                Enterprise e=selected(t,items);
                // Continue only if the user confirms Delete enterprise?.
                if(yes("Delete enterprise?")) {
                    // Remove an empty enterprise only when permitted.
                    service.deleteEnterprise(user,e);
                    // Save changes and rebuild the workspace, returning to tab 4.
                    refresh(4);
                }
            }));
        }
        // Return the enterprise directory panel with its table and action controls.
        return tablePane("Enterprise directory",t,b);
    }
    // Collect enterprise name and country for creation or update.
    void editEnterprise(Enterprise e) {
        // Create text input fields, prefilled from the record when editing.
        JTextField n=field(e==null?"":e.name),c=field(e==null?"":e.country);
        // Continue only if the user confirms Enterprise.
        if(confirm("Enterprise",form("Name",n,"Country",c))) {
            // Create an enterprise when the form is not editing an existing one.
            if(e==null)service.addEnterprise(user,n.getText(),c.getText());
            // Handle the alternative when the previous condition is false.
            else service.updateEnterprise(user,e,n.getText(),c.getText());
            // Save changes and rebuild the workspace, returning to tab 4.
            refresh(4);
        }
    }
    // Display organization records and CRUD actions within scope.
    JPanel organizations() {
        // Flatten all permitted enterprises’ department lists into one organization directory.
        List<Organization> items=scopedEnterprises().stream().flatMap(e->e.organizations.stream()).toList();
        // Initialize an empty, dynamically sized ArrayList for rows.
        List<Object[]> rows=new ArrayList<>();
        // Traverse the visible objects with an enhanced for loop and construct a display row for each one.
        for(Organization o:items)rows.add(new Object[]{o.id.substring(0,8),o.name,service.model.enterpriseName(o.enterpriseId)});
        // Create the table with the listed column headings and populated rows.
        JTable t=table(new String[]{"ID","Organization","Enterprise"},rows);
        // Return the organization directory panel with its table and action controls.
        return tablePane("Organization directory",t,buttons(button("Create",()-> {
            // Create a dropdown for selecting e.
            JComboBox<Enterprise> e=new JComboBox<>(scopedEnterprises().toArray(Enterprise[]::new));
            // Create text input fields, prefilled from the record when editing.
            JTextField name=field("");
            // Continue only if the user confirms New organization.
            if(confirm("New organization",form("Enterprise",e,"Name",name))) {
                // Read the selected dropdown value and cast it to the expected model type.
                Enterprise ent=(Enterprise)e.getSelectedItem();
                // Enforce a business rule; reject the operation with “Enterprise required.” if the condition fails.
                Service.require(ent!=null,"Enterprise required.");
                // Create an organization under an enterprise.
                service.addOrg(user,ent,name.getText());
                // Save changes and rebuild the workspace, returning to tab 4.
                refresh(4);
            }
        // Finish the preceding action and attach the next button handler.
        }),button("Edit",()-> {
            // Retrieve the selected domain object from the table’s underlying list.
            Organization o=selected(t,items);
            // Rename an organization.
            service.updateOrg(user,o,prompt("Organization name",o.name));
            // Save changes and rebuild the workspace, returning to tab 4.
            refresh(4);
        // Finish the preceding action and attach the next button handler.
        }),button("Delete",()-> {
            // Retrieve the selected domain object from the table’s underlying list.
            Organization o=selected(t,items);
            // Continue only if the user confirms Delete organization?.
            if(yes("Delete organization?")) {
                // Delete an organization only when no account references it.
                service.deleteOrg(user,o);
                // Save changes and rebuild the workspace, returning to tab 4.
                refresh(4);
            }
        })));
    }
    // Display scoped user accounts and account management actions.
    JPanel accounts() {
        // List user accounts only in the current administrator’s authorized enterprise scope.
        List<Account> items=service.model.accounts.stream().filter(a->service.scope(user,a.enterpriseId)).toList();
        // Initialize an empty, dynamically sized ArrayList for rows.
        List<Object[]> rows=new ArrayList<>();
        // Traverse the visible objects with an enhanced for loop and construct a display row for each one.
        for(Account a:items)rows.add(new Object[]{a.username,a.name,a.email,a.age,a.role,service.model.enterpriseName(a.enterpriseId),service.model.orgName(a.orgId)});
        // Create the table with the listed column headings and populated rows.
        JTable t=table(new String[]{"Username","Name","Email","Age","Role","Enterprise","Organization"},rows);
        // Return the account directory panel with its table and action controls.
        return tablePane("Account directory",t,buttons(button("Create",()->editAccount(null)),button("Edit / reset password",()->editAccount(selected(t,items))),button("Delete",()-> {
            // Retrieve the selected domain object from the table’s underlying list.
            Account a=selected(t,items);
            // Continue only if the user confirms Delete account?.
            if(yes("Delete account?")) {
                // Delete an account without breaking incident history.
                service.deleteAccount(user,a);
                // Save changes and rebuild the workspace, returning to tab 4.
                refresh(4);
            }
        })));
    }
    // Collect user identity, role, organization and password details.
    void editAccount(Account a) {
        // Create text input fields, prefilled from the record when editing.
        JTextField username=field(a==null?"":a.username),name=field(a==null?"":a.name),email=field(a==null?"":a.email);
        // Create a bounded numeric spinner with the specified default, minimum, maximum and step.
        JSpinner age=new JSpinner(new SpinnerNumberModel(a==null?25:a.age,18,120,1));
        // Create a masked password input field.
        JPasswordField password=new JPasswordField(25);
        // Create a dropdown for selecting roles.
        JComboBox<Role> roles=new JComboBox<>(Arrays.stream(Role.values()).filter(r->user.role==Role.SYSTEM_ADMIN||!r.admin()).toArray(Role[]::new));
        // Create a dropdown for selecting enterprises.
        JComboBox<Enterprise> enterprises=new JComboBox<>(scopedEnterprises().toArray(Enterprise[]::new));
        // Create a dropdown for selecting orgs.
        JComboBox<Organization> orgs=new JComboBox<>();
        // Define a reusable callback that rebuilds the dependent dropdown.
        Runnable populate=()-> {
            // Clear the dependent dropdown before repopulating it.
            orgs.removeAllItems();
            // Read the selected dropdown value and cast it to the expected model type.
            Enterprise e=(Enterprise)enterprises.getSelectedItem();
            // Populate the organization dropdown with departments belonging to the selected enterprise.
            if(e!=null)for(Organization o:e.organizations)orgs.addItem(o);
        };
        // Register the callback to run when the user activates or changes this control.
        enterprises.addActionListener(e->populate.run());
        // Populate the dependent dropdown using the current selection.
        populate.run();
        // Use the full account creation form for new users and a shorter profile/password form for existing users.
        JPanel form=a==null?form("Username",username,"Name",name,"Email",email,"Age",age,"Role",roles,"Enterprise",enterprises,"Organization",orgs,"Password",password):form("Username",username,"Name",name,"Email",email,"Age",age,"New password (optional)",password);
        // Continue only if the user confirms Account.
        if(confirm("Account",form)) {
            // Create a new account; the existing-account branch instead updates profile details.
            if(a==null) {
                // Read the selected dropdown value and cast it to the expected model type.
                Role r=(Role)roles.getSelectedItem();
                // Read the selected dropdown value and cast it to the expected model type.
                Enterprise e=(Enterprise)enterprises.getSelectedItem();
                // Read the selected dropdown value and cast it to the expected model type.
                Organization o=(Organization)orgs.getSelectedItem();
                // Create an authorized account with a hashed password.
                service.addAccount(user,username.getText(),name.getText(),email.getText(),(int)age.getValue(),r,r==Role.SYSTEM_ADMIN||e==null?null:e.id,r.admin()||o==null?null:o.id,password.getPassword());
            }
            // Handle the alternative when the previous condition is false.
            else service.updateAccount(user,a,username.getText(),name.getText(),email.getText(),(int)age.getValue(),password.getPassword());
            // Save changes and rebuild the workspace, returning to tab 4.
            refresh(4);
        }
    }
    // Display the chronological audit history.
    JPanel audit() {
        // Create the p container using the selected layout manager.
        JPanel p=panel(new BorderLayout(8,8));
        // Add the Audit history label to the panel.
        p.add(label("Audit history",22),BorderLayout.NORTH);
        // Create a multi-line text area for details or notes.
        JTextArea a=new JTextArea(String.join("\n",service.model.audit));
        // Make this text component read-only.
        a.setEditable(false);
        // Add a scrollable view so long content remains accessible.
        p.add(new JScrollPane(a));
        // Return the constructed panel to the caller.
        return p;
    }
    // Provide a confirmed reset to synthetic demonstration data.
    JPanel configuration() {
        // Create the p container using the selected layout manager.
        JPanel p=panel(new BorderLayout(8,8));
        // Add the Demo data configuration label to the panel.
        p.add(label("Demo data configuration",22),BorderLayout.NORTH);
        // Create a multi-line text area for details or notes.
        JTextArea a=new JTextArea("Generate 4 international enterprises, 8 organizations, 10 specialist roles, 15 incidents and 27 work requests.\n\nThis action replaces the current dataset and restores demo accounts.\nMode: "+(offline?"Offline deterministic test fixture":"Java Faker synthetic generation"));
        // Make this text component read-only.
        a.setEditable(false);
        // Wrap long text at the component width.
        a.setLineWrap(true);
        // Append the child component to the parent panel.
        p.add(a);
        // Create the Reset and generate demo data action control(s) and connect the callback.
        p.add(buttons(button("Reset and generate demo data",()-> {
            // Continue only if the user confirms Replace ALL local application data?.
            if(yes("Replace ALL local application data?")) {
                // Replace the entire model with a freshly generated demonstration dataset.
                service=new Service(new Seed(offline).create());
                // Persist the latest application state.
                save();
                // Show the login screen and clear the signed-in user.
                loginPage();
            }
        })),BorderLayout.SOUTH);
        // Return the constructed panel to the caller.
        return p;
    }
}
