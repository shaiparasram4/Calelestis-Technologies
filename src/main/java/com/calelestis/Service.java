/*
 * Calelestis Technologies | Global Security Operations System
 * Student / project owner: Shai Rashada-Parasram
 * Northeastern University | INFO 5100 Final Project
 */
// Place this source file in the shared com.calelestis Java package.
package com.calelestis;
// Use the nested domain classes and enums without the Model prefix.
import static com.calelestis.Model.*;
// Use UTC timestamps for creation, audit and request updates.
import java.time.Instant;
// Import collections, UUIDs, locale and utility classes.
import java.util.*;
/** Business rules are enforced here, not only by Swing controls. */
// Centralize authorization, validation and business rules outside the UI.
public final class Service {
    // Keep a reference to the shared domain model used by all service operations.
    public final Model model;
    // Track failed login counts by normalized username.
    private final Map<String,Integer> failures=new HashMap<>();
    // Track when each temporarily blocked username may retry.
    private final Map<String,Instant> blocked=new HashMap<>();
    // Bind business operations to a non-null model.
    public Service(Model m) {
        // Update model with the new value.
        model=Objects.requireNonNull(m);
    }
    // Reject a failed business rule with a helpful exception.
    static void require(boolean ok,String message) {
        // Throw a validation exception if the required condition is false.
        if(!ok)throw new IllegalArgumentException(message);
    }
    // Validate and trim a required text field.
    static String required(String s,String field) {
        // Enforce a business rule; reject the operation with “ is required.” if the condition fails.
        require(s!=null&&!s.isBlank(),field+" is required.");
        // Return validated text after removing leading and trailing whitespace.
        return s.trim();
    }
    // Authenticate a user and apply failed-attempt throttling.
    public Account login(String username,char[] password) {
        // Normalize the username safely and consistently before looking it up.
        String key=username==null?"":username.trim().toLowerCase(Locale.ROOT);
        // Attempt the following operation; exceptions are handled by the matching catch or finally block.
        try {
            // Reject invalid input or access: Too many attempts. Try again in 60 seconds.
            if(blocked.getOrDefault(key,Instant.EPOCH).isAfter(Instant.now()))throw new IllegalArgumentException("Too many attempts. Try again in 60 seconds.");
            // Find the account with this username, ignoring case; return null if it does not exist.
            Account a=model.accounts.stream().filter(x->x.username.equalsIgnoreCase(key)).findFirst().orElse(null);
            // Handle a failed password or inactive/missing account.
            if(!Security.verify(a,password)) {
                // Increment the failed-attempt counter; lock this username after five failures.
                if(failures.merge(key,1,Integer::sum)>=5) {
                    // Set the end of the temporary lockout to 60 seconds from now.
                    blocked.put(key,Instant.now().plusSeconds(60));
                    // Clear the accumulated failure counter for this username.
                    failures.remove(key);
                }
                // Stop this operation and report Invalid username or password..
                throw new IllegalArgumentException("Invalid username or password.");
            }
            // Clear the accumulated failure counter for this username.
            failures.remove(key);
            // Remove any prior lockout after a successful sign-in.
            blocked.remove(key);
            // Append an audit event recording signed in.
            audit(a,"Signed in");
            // Return the account to the caller.
            return a;
        }
        // Run cleanup even if the preceding operation fails.
        finally {
            // Overwrite the caller-supplied password character array after use.
            if(password!=null)Arrays.fill(password,'\0');
        }
    }
    // Record an audit event with timestamp and actor.
    public void audit(Account a,String action) {
        // Append the new record to its owning collection.
        model.audit.add(Instant.now()+" | "+(a==null?"CONFIG":a.username)+" | "+action);
    }
    // Require an active account belonging to this model.
    void actor(Account a) {
        // Enforce a business rule; reject the operation with “Active account required.” if the condition fails.
        require(a!=null&&a.active&&model.account(a.id)==a,"Active account required.");
    }
    // Check system-wide or matching enterprise admin authority.
    public boolean scope(Account a,String enterpriseId) {
        // Return the result of the role and enterprise permission checks.
        return a!=null&&a.active&&(a.role==Role.SYSTEM_ADMIN||a.role==Role.ENTERPRISE_ADMIN&&Objects.equals(a.enterpriseId,enterpriseId));
    }
    // Require a system administrator.
    void system(Account a) {
        // Verify the actor is an active account in the current model.
        actor(a);
        // Enforce a business rule; reject the operation with “System administrator required.” if the condition fails.
        require(a.role==Role.SYSTEM_ADMIN,"System administrator required.");
    }
    // Require an administrator authorized for the enterprise.
    void admin(Account a,String e) {
        // Verify the actor is an active account in the current model.
        actor(a);
        // Enforce a business rule; reject the operation with “Outside administrative scope.” if the condition fails.
        require(scope(a,e),"Outside administrative scope.");
    }
    // Create and register a new enterprise.
    public Enterprise addEnterprise(Account a,String name,String country) {
        // Check that the actor has system administrator authority.
        system(a);
        // Construct the enterprise domain object using the supplied attributes.
        Enterprise e=new Enterprise(required(name,"Name"),required(country,"Country"));
        // Append the new record to its owning collection.
        model.network.enterprises.add(e);
        // Append an audit event recording created enterprise .
        audit(a,"Created enterprise "+e.id);
        // Return the enterprise to the caller.
        return e;
    }
    // Validate and update enterprise details.
    public void updateEnterprise(Account a,Enterprise e,String name,String country) {
        // Check administrator permissions for the target enterprise.
        admin(a,e.id);
        // Validate both enterprise fields before changing either of them.
        String n=required(name,"Name"),c=required(country,"Country");
        // Update e name with the new value.
        e.name=n;
        // Update e country with the new value.
        e.country=c;
        // Append an audit event recording updated enterprise .
        audit(a,"Updated enterprise "+e.id);
    }
    // Remove an empty enterprise only when permitted.
    public void deleteEnterprise(Account a,Enterprise e) {
        // Check that the actor has system administrator authority.
        system(a);
        // Enforce a business rule; reject the operation with “Remove organizations and accounts first.” if the condition fails.
        require(e.organizations.isEmpty()&&model.accounts.stream().noneMatch(x->e.id.equals(x.enterpriseId)),"Remove organizations and accounts first.");
        // Remove the specified record from its owning collection.
        model.network.enterprises.remove(e);
        // Append an audit event recording deleted enterprise .
        audit(a,"Deleted enterprise "+e.id);
    }
    // Create an organization under an enterprise.
    public Organization addOrg(Account a,Enterprise e,String name) {
        // Check administrator permissions for the target enterprise.
        admin(a,e.id);
        // Construct the organization domain object using the supplied attributes.
        Organization o=new Organization(e.id,required(name,"Name"));
        // Append the new record to its owning collection.
        e.organizations.add(o);
        // Append an audit event recording created organization .
        audit(a,"Created organization "+o.id);
        // Return the organization to the caller.
        return o;
    }
    // Rename an organization.
    public void updateOrg(Account a,Organization o,String name) {
        // Check administrator permissions for the target enterprise.
        admin(a,o.enterpriseId);
        // Update o name with the new value.
        o.name=required(name,"Name");
        // Append an audit event recording updated organization .
        audit(a,"Updated organization "+o.id);
    }
    // Delete an organization only when no account references it.
    public void deleteOrg(Account a,Organization o) {
        // Check administrator permissions for the target enterprise.
        admin(a,o.enterpriseId);
        // Enforce a business rule; reject the operation with “Remove organization accounts first.” if the condition fails.
        require(model.accounts.stream().noneMatch(x->o.id.equals(x.orgId)),"Remove organization accounts first.");
        // Remove the specified record from its owning collection.
        model.enterprise(o.enterpriseId).organizations.remove(o);
        // Append an audit event recording deleted organization .
        audit(a,"Deleted organization "+o.id);
    }
    // Check identity fields, uniqueness, role and organizational scope.
    void validateAccount(Account editor,Account existing,String username,String name,String email,int age,Role role,String e,String o) {
        // Enforce a business rule; reject the operation with “Username must be 4-30 letters/numbers or ._- and start with a letter.” if the condition fails.
        require(username!=null&&username.matches("[A-Za-z][A-Za-z0-9_.-]{3,29}"),"Username must be 4-30 letters/numbers or ._- and start with a letter.");
        // Enforce a business rule; reject the operation with “Enter a valid name.” if the condition fails.
        require(name!=null&&name.trim().matches("[\\p{L}][\\p{L} .'-]{1,79}"),"Enter a valid name.");
        // Enforce a business rule; reject the operation with “Enter a valid email.” if the condition fails.
        require(email!=null&&email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"),"Enter a valid email.");
        // Enforce a business rule; reject the operation with “Age must be 18-120.” if the condition fails.
        require(age>=18&&age<=120,"Age must be 18-120.");
        // Enforce a business rule; reject the operation with “Role required.” if the condition fails.
        require(role!=null,"Role required.");
        // Enforce a business rule; reject the operation with “Username already exists.” if the condition fails.
        require(model.accounts.stream().noneMatch(x->x!=existing&&x.username.equalsIgnoreCase(username)),"Username already exists.");
        // Apply this branch only when the role condition is met (system admin).
        if(role==Role.SYSTEM_ADMIN) {
            // Check that the actor has system administrator authority.
            system(editor);
            // Enforce a business rule; reject the operation with “System admin has no enterprise scope.” if the condition fails.
            require(e==null&&o==null,"System admin has no enterprise scope.");
        }
        // Handle the alternative when the previous condition is false.
        else {
            // Check administrator permissions for the target enterprise.
            admin(editor,e);
            // Enforce a business rule; reject the operation with “Enterprise required.” if the condition fails.
            require(model.enterprise(e)!=null,"Enterprise required.");
            // Apply this branch only when the role condition is met (enterprise admin).
            if(role==Role.ENTERPRISE_ADMIN) {
                // Check that the actor has system administrator authority.
                system(editor);
                // Enforce a business rule; reject the operation with “Enterprise admin has no organization.” if the condition fails.
                require(o==null,"Enterprise admin has no organization.");
            }
            // Handle the alternative when the previous condition is false.
            else {
                // Find the selected organization so its parent enterprise can be validated.
                Organization org=model.organization(o);
                // Enforce a business rule; reject the operation with “Choose an organization in the enterprise.” if the condition fails.
                require(org!=null&&org.enterpriseId.equals(e),"Choose an organization in the enterprise.");
            }
        }
    }
    // Create an authorized account with a hashed password.
    public Account addAccount(Account editor,String username,String name,String email,int age,Role role,String e,String o,char[] pass) {
        // Validate the account fields, unique username and role scope before saving.
        validateAccount(editor,null,username,name,email,age,role,e,o);
        // Construct the account domain object using the supplied attributes.
        Account a=new Account(username,name,email,age,role,e,o);
        // Validate and securely hash the supplied password with a new salt.
        Security.setPassword(a,pass);
        // Append the new record to its owning collection.
        model.accounts.add(a);
        // Append an audit event recording created account .
        audit(editor,"Created account "+username);
        // Return the account to the caller.
        return a;
    }
    // Update account details and optionally reset its password.
    public void updateAccount(Account editor,Account a,String username,String name,String email,int age,char[] password) {
        // Check administrator permissions for the target enterprise.
        admin(editor,a.enterpriseId);
        // Enforce a business rule; reject the operation with “Only system admin may edit enterprise admins.” if the condition fails.
        require(a.role!=Role.ENTERPRISE_ADMIN||editor.role==Role.SYSTEM_ADMIN,"Only system admin may edit enterprise admins.");
        // Validate the account fields, unique username and role scope before saving.
        validateAccount(editor,a,username,name,email,age,a.role,a.enterpriseId,a.orgId);
        // Change the stored password hash only when a nonempty replacement password is supplied.
        if(password!=null&&password.length>0)Security.setPassword(a,password);
        // Update a username with the new value.
        a.username=username;
        // Update a name with the new value.
        a.name=name;
        // Update a email with the new value.
        a.email=email;
        // Update a age with the new value.
        a.age=age;
        // Append an audit event recording updated account .
        audit(editor,"Updated account "+username);
    }
    // Delete an account without breaking incident history.
    public void deleteAccount(Account editor,Account a) {
        // Check administrator permissions for the target enterprise.
        admin(editor,a.enterpriseId);
        // Enforce a business rule; reject the operation with “Cannot delete your own account.” if the condition fails.
        require(editor!=a,"Cannot delete your own account.");
        // Enforce a business rule; reject the operation with “Only system admin may delete enterprise admins.” if the condition fails.
        require(a.role!=Role.ENTERPRISE_ADMIN||editor.role==Role.SYSTEM_ADMIN,"Only system admin may delete enterprise admins.");
        // Enforce a business rule; reject the operation with “Account is referenced by incident history.” if the condition fails.
        require(model.requests.stream().noneMatch(r->r.senderId.equals(a.id)||r.recipientId.equals(a.id))&&model.incidents.stream().noneMatch(i->i.ownerId.equals(a.id)),"Account is referenced by incident history.");
        // Remove the specified record from its owning collection.
        model.accounts.remove(a);
        // Append an audit event recording deleted account .
        audit(editor,"Deleted account "+a.username);
    }
    // Decide whether the account may see an incident.
    public boolean visible(Account a,Incident i) {
        // Apply this branch only when the role condition is met (system admin).
        if(a.role==Role.SYSTEM_ADMIN)return true;
        // Resolve the incident owner’s account using its stored ID.
        Account owner=model.account(i.ownerId);
        // Apply this branch only when the role condition is met (enterprise admin).
        if(a.role==Role.ENTERPRISE_ADMIN&&owner!=null&&scope(a,owner.enterpriseId))return true;
        // Always allow the incident owner to view their own incident.
        if(i.ownerId.equals(a.id))return true;
        // Search or filter the collection using the stated predicate and return the resulting value or list.
        return model.requests.stream().anyMatch(r->r.incidentId.equals(i.id)&&canView(a,r));
    }
    // Decide whether the account may see a work request.
    public boolean canView(Account a,WorkRequest r) {
        // Apply this branch only when the role condition is met (system admin).
        if(a.role==Role.SYSTEM_ADMIN||r.senderId.equals(a.id)||r.recipientId.equals(a.id))return true;
        // Resolve both parties to check whether an enterprise administrator has oversight.
        Account s=model.account(r.senderId),t=model.account(r.recipientId);
        // Return the result of the role and enterprise permission checks.
        return a.role==Role.ENTERPRISE_ADMIN&&(s!=null&&scope(a,s.enterpriseId)||t!=null&&scope(a,t.enterpriseId));
    }
    // Validate required incident details and the risk scale.
    void incidentFields(String title,String category,String description,int impact,int likelihood) {
        // Reject a missing or blank title field.
        required(title,"Title");
        // Reject a missing or blank category field.
        required(category,"Category");
        // Reject a missing or blank description field.
        required(description,"Description");
        // Enforce a business rule; reject the operation with “Scores must be 1-5.” if the condition fails.
        require(impact>=1&&impact<=5&&likelihood>=1&&likelihood<=5,"Scores must be 1-5.");
    }
    // Allow a SOC analyst to register an incident.
    public Incident createIncident(Account a,String title,String category,String description,int impact,int likelihood) {
        // Verify the actor is an active account in the current model.
        actor(a);
        // Enforce a business rule; reject the operation with “Only SOC analysts report incidents.” if the condition fails.
        require(a.role==Role.SOC_ANALYST,"Only SOC analysts report incidents.");
        // Validate incident details and the 1–5 risk inputs.
        incidentFields(title,category,description,impact,likelihood);
        // Construct the incident domain object using the supplied attributes.
        Incident i=new Incident(title,category,description,a.id,impact,likelihood);
        // Append the new record to its owning collection.
        model.incidents.add(i);
        // Append an audit event recording created incident .
        audit(a,"Created incident "+i.id);
        // Return the incident to the caller.
        return i;
    }
    // Allow authorized changes to an open incident.
    public void updateIncident(Account a,Incident i,String title,String category,String description,int impact,int likelihood) {
        // Verify the actor is an active account in the current model.
        actor(a);
        // Enforce a business rule; reject the operation with “Incident is closed or outside scope.” if the condition fails.
        require(!i.closed&&(i.ownerId.equals(a.id)||a.role==Role.INCIDENT_MANAGER&&visible(a,i)),"Incident is closed or outside scope.");
        // Validate incident details and the 1–5 risk inputs.
        incidentFields(title,category,description,impact,likelihood);
        // Update i title with the new value.
        i.title=title;
        // Update i category with the new value.
        i.category=category;
        // Update i description with the new value.
        i.description=description;
        // Update i impact with the new value.
        i.impact=impact;
        // Update i likelihood with the new value.
        i.likelihood=likelihood;
        // Append an audit event recording updated incident .
        audit(a,"Updated incident "+i.id);
    }
    // Remove an unlinked open incident owned by the user.
    public void deleteIncident(Account a,Incident i) {
        // Verify the actor is an active account in the current model.
        actor(a);
        // Enforce a business rule; reject the operation with “Only the owner can delete an open incident.” if the condition fails.
        require(i.ownerId.equals(a.id)&&!i.closed,"Only the owner can delete an open incident.");
        // Enforce a business rule; reject the operation with “Incident has work request history.” if the condition fails.
        require(model.requests.stream().noneMatch(r->r.incidentId.equals(i.id)),"Incident has work request history.");
        // Remove the specified record from its owning collection.
        model.incidents.remove(i);
        // Append an audit event recording deleted incident .
        audit(a,"Deleted incident "+i.id);
    }
    // Validate routing and create a work request.
    public WorkRequest send(Account a,Incident i,Account recipient,RequestType type,String notes) {
        // Verify the actor is an active account in the current model.
        actor(a);
        // Enforce a business rule; reject the operation with “Open visible incident required.” if the condition fails.
        require(i!=null&&visible(a,i)&&!i.closed,"Open visible incident required.");
        // Enforce a business rule; reject the operation with “Invalid request route.” if the condition fails.
        require(type!=null&&a.role==type.from&&recipient!=null&&recipient.active&&recipient.role==type.to&&!recipient.id.equals(a.id),"Invalid request route.");
        // Construct the work request domain object using the supplied attributes.
        WorkRequest r=new WorkRequest(i.id,a.id,recipient.id,type,required(notes,"Notes"));
        // Append the new record to its owning collection.
        model.requests.add(r);
        // Append an audit event recording sent .
        audit(a,"Sent "+type+" "+r.id);
        // Return the work request to the caller.
        return r;
    }
    // Enforce the permitted request lifecycle and record update notes.
    public void transition(Account a,WorkRequest r,Status next,String notes) {
        // Verify the actor is an active account in the current model.
        actor(a);
        // Enforce a business rule; reject the operation with “Request and status required.” if the condition fails.
        require(r!=null&&next!=null,"Request and status required.");
        // Determine whether the actor sent or received this request.
        boolean sender=r.senderId.equals(a.id),receiver=r.recipientId.equals(a.id);
        // Allow the sender to cancel an open task, or the recipient to progress OPEN → ACCEPTED → IN_PROGRESS → COMPLETED.
        boolean valid=sender&&r.status==Status.OPEN&&next==Status.CANCELLED||receiver&&(r.status==Status.OPEN&&next==Status.ACCEPTED||r.status==Status.ACCEPTED&&next==Status.IN_PROGRESS||r.status==Status.IN_PROGRESS&&next==Status.COMPLETED);
        // Enforce a business rule; reject the operation with “Status transition not permitted.” if the condition fails.
        require(valid,"Status transition not permitted.");
        // Update r notes+ with the new value.
        r.notes+="\n"+a.username+": "+required(notes,"Update notes");
        // Update r status with the new value.
        r.status=next;
        // Update r updated with the new value.
        r.updated=Instant.now();
        // Append an audit event recording request .
        audit(a,"Request "+r.id+" -> "+next);
    }
    // Close a case after the assigned compliance review and all requests are finished.
    public void close(Account a,Incident i) {
        // Verify the actor is an active account in the current model.
        actor(a);
        // Enforce a business rule; reject the operation with “Compliance officer required.” if the condition fails.
        require(a.role==Role.COMPLIANCE&&visible(a,i)&&!i.closed,"Compliance officer required.");
        // Enforce a business rule; reject the operation with “Complete the compliance review first.” if the condition fails.
        require(model.requests.stream().anyMatch(r->r.incidentId.equals(i.id)&&r.type==RequestType.COMPLIANCE_REVIEW&&r.recipientId.equals(a.id)&&r.status==Status.COMPLETED),"Complete the compliance review first.");
        // Enforce a business rule; reject the operation with “Finish all open requests first.” if the condition fails.
        require(model.requests.stream().filter(r->r.incidentId.equals(i.id)).allMatch(r->r.status==Status.COMPLETED||r.status==Status.CANCELLED),"Finish all open requests first.");
        // Update i closed with the new value.
        i.closed=true;
        // Append an audit event recording closed incident .
        audit(a,"Closed incident "+i.id);
    }
    // Count visible work requests by status using Collection and Iterator.
    public Map<Status,Integer> report(Account a) {
        // Verify the actor is an active account in the current model.
        actor(a);
        // Initialize a map keyed by enum values for efficient lookup or counting.
        Map<Status,Integer> counts=new EnumMap<>(Status.class);
        // Use an enhanced for loop to initialize each possible status count to zero.
        for(Status s:Status.values())counts.put(s,0);
        // Use the Collection interface to refer to the underlying request list.
        Collection<WorkRequest> items=model.requests;
        // Obtain an explicit Iterator to traverse the collection without exposing its storage.
        Iterator<WorkRequest> iterator=items.iterator();
        // Continue while there is another request to inspect.
        while(iterator.hasNext()) {
            // Retrieve the next WorkRequest from the iterator.
            WorkRequest r=iterator.next();
            // Count a request only if the current user can view it; merge adds one to its status total.
            if(canView(a,r))counts.merge(r.status,1,Integer::sum);
        }
        // Return the status totals to the caller.
        return counts;
    }
}
