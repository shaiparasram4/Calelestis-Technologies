/*
 * Calelestis Technologies | Global Security Operations System
 * Student / project owner: Shai Rashada-Parasram
 * Northeastern University | INFO 5100 Final Project
 */
// Place this source file in the shared com.calelestis Java package.
package com.calelestis;
// Use the nested domain classes and enums without the Model prefix.
import static com.calelestis.Model.*;
// Use paths and file operations for local storage and reports.
import java.nio.file.*;
// Import collections, UUIDs, locale and utility classes.
import java.util.*;
/** Executable integration checks. Run --offline only when Maven dependencies are unavailable. */
// Exercise the core business logic through executable integration checks.
public final class SelfTest {
    // Declare the passed field.
    static int passed;
    // Assert a condition and record a successful integration check.
    static void check(boolean ok,String name) {
        // Fail the automated test if the expected condition is false.
        if(!ok)throw new AssertionError(name);
        // Print a test result to the console.
        System.out.println("PASS: "+name);
        // Increment the total number of passing checks.
        passed++;
    }
    // Verify that an invalid operation is rejected.
    static void rejected(Runnable action,String name) {
        // Attempt the following operation; exceptions are handled by the matching catch or finally block.
        try {
            // Invoke the supplied action callback.
            action.run();
            // Stop this operation and report Expected rejection: .
            throw new AssertionError("Expected rejection: "+name);
        }
        // Handle IllegalArgumentException raised by the preceding operation.
        catch(IllegalArgumentException e) {
            // Record success because the expected exception was caught.
            check(true,name);
        }
    }
    // Application entry point.
    public static void main(String[] args)throws Exception {
        // Generate a new demonstration model using the selected data mode.
        Model m=new Seed(Arrays.asList(args).contains("--offline")).create();
        // Construct a service that applies business rules to the selected model.
        Service s=new Service(m);
        // Authenticate the supplied username and password and obtain the corresponding account.
        Account admin=s.login("admin",Seed.DEMO_PASSWORD.toCharArray());
        // Verify test condition: four enterprises.
        check(m.network.enterprises.size()==4,"four enterprises");
        // Verify test condition: eight organizations.
        check(m.network.enterprises.stream().mapToInt(e->e.organizations.size()).sum()==8,"eight organizations");
        // Verify test condition: ten operational roles.
        check(m.accounts.stream().filter(a->!a.role.admin()).map(a->a.role).distinct().count()==10,"ten operational roles");
        // Verify test condition: 27 seeded requests.
        check(m.requests.size()==27,"27 seeded requests");
        // Verify test condition: 15 seeded incidents.
        check(m.incidents.size()==15,"15 seeded incidents");
        // Verify test condition: cross-enterprise requests.
        check(m.requests.stream().filter(r->!Objects.equals(m.account(r.senderId).enterpriseId,m.account(r.recipientId).enterpriseId)).count()>=2,"cross-enterprise requests");
        // Verify test condition: cross-organization requests.
        check(m.requests.stream().filter(r->!Objects.equals(m.account(r.senderId).orgId,m.account(r.recipientId).orgId)).count()>=2,"cross-organization requests");
        // Test rejection of an invalid operation: wrong password rejected.
        rejected(()->s.login("admin","wrong".toCharArray()),"wrong password rejected");
        // Verify test condition: password not stored in plaintext.
        check(!Arrays.equals(admin.hash,Seed.DEMO_PASSWORD.getBytes()),"password not stored in plaintext");
        // Authenticate the supplied username and password and obtain the corresponding account.
        Account soc=s.login("soc_analyst",Seed.DEMO_PASSWORD.toCharArray()),manager=s.login("incident_manager",Seed.DEMO_PASSWORD.toCharArray());
        // Authenticate the supplied username and password and obtain the corresponding account.
        Account ea=s.login("enterprise1",Seed.DEMO_PASSWORD.toCharArray());
        // Test rejection of an invalid operation: enterprise admin restricted to own enterprise.
        rejected(()->s.addOrg(ea,m.network.enterprises.get(1),"Unauthorized"),"enterprise admin restricted to own enterprise");
        // Test rejection of an invalid operation: specialist denied admin operations.
        rejected(()->s.addEnterprise(soc,"Unauthorized","US"),"specialist denied admin operations");
        // Create a temporary enterprise to exercise the relevant business operation.
        Enterprise e=s.addEnterprise(admin,"Test enterprise","France");
        // Validate and update enterprise details.
        s.updateEnterprise(admin,e,"Renamed enterprise","France");
        // Create a temporary organization to exercise the relevant business operation.
        Organization o=s.addOrg(admin,e,"Test org");
        // Rename an organization.
        s.updateOrg(admin,o,"Renamed org");
        // Test rejection of an invalid operation: invalid email rejected.
        rejected(()->s.addAccount(admin,"test1","Test Person","bad",30,Role.SOC_ANALYST,e.id,o.id,Seed.DEMO_PASSWORD.toCharArray()),"invalid email rejected");
        // Test rejection of an invalid operation: weak password rejected.
        rejected(()->s.addAccount(admin,"test1","Test Person","test@example.test",30,Role.SOC_ANALYST,e.id,o.id,"weak".toCharArray()),"weak password rejected");
        // Create a temporary account to exercise the relevant business operation.
        Account temp=s.addAccount(admin,"test1","Test Person","test@example.test",30,Role.SOC_ANALYST,e.id,o.id,Seed.DEMO_PASSWORD.toCharArray());
        // Update account details and optionally reset its password.
        s.updateAccount(admin,temp,"test2","Updated Person","updated@example.test",31,new char[0]);
        // Verify test condition: account update.
        check(temp.username.equals("test2")&&temp.age==31,"account update");
        // Delete an account without breaking incident history.
        s.deleteAccount(admin,temp);
        // Delete an organization only when no account references it.
        s.deleteOrg(admin,o);
        // Remove an empty enterprise only when permitted.
        s.deleteEnterprise(admin,e);
        // Verify test condition: admin CRUD.
        check(m.enterprise(e.id)==null&&m.account(temp.id)==null,"admin CRUD");
        // Create a temporary incident to exercise the relevant business operation.
        Incident i=s.createIncident(soc,"Test incident","Phishing","Synthetic test",5,5);
        // Verify test condition: risk scoring.
        check(i.severity()==Severity.CRITICAL,"risk scoring");
        // Verify test condition: incident not visible before routing.
        check(!s.visible(manager,i),"incident not visible before routing");
        // Allow authorized changes to an open incident.
        s.updateIncident(soc,i,"Updated incident","Phishing","Synthetic test",4,4);
        // Verify test condition: incident update recalculates risk.
        check(i.severity()==Severity.HIGH,"incident update recalculates risk");
        // Create a temporary workrequest to exercise the relevant business operation.
        WorkRequest r=s.send(soc,i,manager,RequestType.TRIAGE,"Review case");
        // Verify test condition: recipient gains case access.
        check(s.visible(manager,i),"recipient gains case access");
        // Test rejection of an invalid operation: sender cannot complete request.
        rejected(()->s.transition(soc,r,Status.COMPLETED,"Wrong actor"),"sender cannot complete request");
        // Test rejection of an invalid operation: invalid transition rejected.
        rejected(()->s.transition(manager,r,Status.COMPLETED,"Skip states"),"invalid transition rejected");
        // Enforce the permitted request lifecycle and record update notes.
        s.transition(manager,r,Status.ACCEPTED,"Accepted");
        // Enforce the permitted request lifecycle and record update notes.
        s.transition(manager,r,Status.IN_PROGRESS,"Working");
        // Enforce the permitted request lifecycle and record update notes.
        s.transition(manager,r,Status.COMPLETED,"Complete");
        // Verify test condition: valid lifecycle.
        check(r.status==Status.COMPLETED,"valid lifecycle");
        // Test rejection of an invalid operation: linked incident protected from deletion.
        rejected(()->s.deleteIncident(soc,i),"linked incident protected from deletion");
        // Create a temporary incident to exercise the relevant business operation.
        Incident disposable=s.createIncident(soc,"Disposable","Other","Temporary",1,1);
        // Remove an unlinked open incident owned by the user.
        s.deleteIncident(soc,disposable);
        // Verify test condition: incident delete.
        check(m.incident(disposable.id)==null,"incident delete");
        // Verify test condition: report totals match model.
        check(s.report(admin).values().stream().mapToInt(Integer::intValue).sum()==m.requests.size(),"report totals match model");
        // Create an isolated temporary directory for test data.
        Path path=Files.createTempDirectory("calelestis-test").resolve("test.ser");
        // Create the local snapshot storage helper at the chosen path.
        Store store=new Store(path);
        // Serialize the current model to its local snapshot.
        store.save(m);
        // Load the saved model from the local snapshot if available.
        Model restored=store.load();
        // Verify test condition: snapshot round trip.
        check(restored.requests.size()==m.requests.size(),"snapshot round trip");
        // Verify test condition: restored authentication.
        check(new Service(restored).login("admin",Seed.DEMO_PASSWORD.toCharArray())!=null,"restored authentication");
        // Delete temporary test artifacts after verification.
        Files.delete(path);
        // Delete temporary test artifacts after verification.
        Files.delete(path.getParent());
        // Print a test result to the console.
        System.out.println("PASS: "+passed+" checks completed");
    }
}
