/*
 * Calelestis Technologies | Global Security Operations System
 * Student / project owner: Shai Rashada-Parasram
 * Northeastern University | INFO 5100 Final Project
 */
// Place this source file in the shared com.calelestis Java package.
package com.calelestis;
// Use the nested domain classes and enums without the Model prefix.
import static com.calelestis.Model.*;
// Invoke Faker provider methods through Java reflection.
import java.lang.reflect.Method;
// Import collections, UUIDs, locale and utility classes.
import java.util.*;
/** Java Faker is required in normal operation; offline fixtures are for local tests only. */
// Generate synthetic configuration and workflow data.
public final class Seed {
    // Define the shared initial password for synthetic demo accounts only.
    public static final String DEMO_PASSWORD="Calelestis!2026";
    // Hold the Java Faker instance without a compile-time reference.
    private final Object faker;
    // Remember whether deterministic test fixtures are selected.
    private final boolean offline;
    // Set up Faker or the deterministic offline fixture mode.
    public Seed(boolean offline) {
        // Initialize this object’s offline field from the constructor argument.
        this.offline=offline;
        // Start with no Faker instance in offline mode.
        Object f=null;
        // Initialize the real Faker dependency only in normal operation.
        if(!offline) {
            // Attempt the following operation; exceptions are handled by the matching catch or finally block.
            try {
                // Load Java Faker with a US locale and seeded random generator using reflection.
                f=Class.forName("com.github.javafaker.Faker").getConstructor(Locale.class,Random.class).newInstance(Locale.US,new Random(5100));
            }
            // Handle ReflectiveOperationException raised by the preceding operation.
            catch(ReflectiveOperationException e) {
                // Stop this operation and report Java Faker missing. Run with Maven (see README)..
                throw new IllegalStateException("Java Faker missing. Run with Maven (see README).",e);
            }
        }
        // Store the initialized Faker instance (null in offline mode).
        faker=f;
    }
    // Call a Faker provider through reflection or return the offline fixture.
    private String fake(String group,String method,String fallback) {
        // Return the supplied deterministic fixture instead of calling Faker during offline tests.
        if(offline)return fallback;
        // Attempt the following operation; exceptions are handled by the matching catch or finally block.
        try {
            // Call the requested Faker group, such as name or company.
            Object provider=faker.getClass().getMethod(group).invoke(faker);
            // Locate the requested generator method within that provider.
            Method m=provider.getClass().getMethod(method);
            // Invoke the generator and convert the synthetic result to text.
            return String.valueOf(m.invoke(provider));
        }
        // Handle ReflectiveOperationException raised by the preceding operation.
        catch(ReflectiveOperationException e) {
            // Stop this operation and report Java Faker data generation failed.
            throw new IllegalStateException("Java Faker data generation failed",e);
        }
    }
    // Build the complete demonstration ecosystem.
    public Model create() {
        // Create a fresh root model for the synthetic ecosystem.
        Model m=new Model();
        // Construct a service that applies business rules to the selected model.
        Service s=new Service(m);
        // Construct the account domain object using the supplied attributes.
        Account root=new Account("admin","System Administrator","admin@example.test",35,Role.SYSTEM_ADMIN,null,null);
        // Validate and securely hash the supplied password with a new salt.
        Security.setPassword(root,DEMO_PASSWORD.toCharArray());
        // Append the new record to its owning collection.
        m.accounts.add(root);
        // Define four fictional international enterprises, each with a country and two departments.
        String[][] names={{"Corporate Cybersecurity","United States","Security Operations","IT Recovery"},{"Threat Intelligence","United Kingdom","Threat Research","Digital Forensics"},{"Incident Response","Canada","Response Coordination","Compliance"},{"Cloud Infrastructure","Germany","Cloud Security","Backup Operations"}};
        // Initialize an empty, dynamically sized ArrayList for orgs.
        List<Organization> orgs=new ArrayList<>();
        // Repeat the loop using the integer index until the stated bound is reached.
        for(int n=0;n<names.length;n++) {
            // Read the enterprise, country and two department names for this row.
            String[] x=names[n];
            // Create the enterprise using the name and country from the configuration row.
            Enterprise e=s.addEnterprise(root,x[0],x[1]);
            // Append the specified model record to its collection.
            orgs.add(s.addOrg(root,e,x[2]));
            // Append the specified model record to its collection.
            orgs.add(s.addOrg(root,e,x[3]));
            // Create an authorized account with a hashed password.
            s.addAccount(root,"enterprise"+(n+1),"Enterprise Administrator","enterprise"+(n+1)+"@example.test",40,Role.ENTERPRISE_ADMIN,e.id,null,DEMO_PASSWORD.toCharArray());
        }
        // Index each seeded specialist account by its enum role for request routing.
        Map<Role,Account> roles=new EnumMap<>(Role.class);
        // Use an enhanced for loop to visit each Role in the collection or enum values.
        for(Role r:Role.values()) {
            // Skip administrator roles; those accounts were created separately.
            if(r.admin())continue;
            // Find the department assigned to this specialist role.
            Organization o=orgs.get(r.seedOrg);
            // Convert the enum role name into a predictable lowercase demonstration username.
            String username=r.name().toLowerCase(Locale.ROOT);
            // Generate synthetic person name using Faker or the offline fallback.
            String name=fake("name","firstName","Demo")+" "+fake("name","lastName","Specialist");
            // Replace generated names that do not meet the application validation rules.
            if(!name.matches("[\\p{L}][\\p{L} .'-]{1,79}"))name="Demo Specialist";
            // Create the specialist account and index it by its role.
            roles.put(r,s.addAccount(root,username,name,username+"@example.test",25+r.ordinal(),r,o.enterpriseId,o.id,DEMO_PASSWORD.toCharArray()));
        }
        // Retrieve the seeded specialist account by its role.
        Account soc=roles.get(Role.SOC_ANALYST);
        // Define the synthetic incident categories used for the demonstration.
        String[] categories={"Phishing","Ransomware","Unauthorized access","Malware","Data exposure"};
        // Repeat the loop using the integer index until the stated bound is reached.
        for(int n=0;n<15;n++) {
            // Cycle through incident categories using the remainder operator.
            String category=categories[n%categories.length];
            // Generate synthetic person name using Faker or the offline fallback.
            String host=fake("company","name","Example Organization "+(n+1));
            // Create a synthetic incident with a rotating category and varied impact/likelihood scores.
            Incident i=s.createIncident(soc,category+" / "+host,category,"Synthetic training incident; no real customer data.",1+n%5,n%5==4?5:1+(n+2)%5);
            // Create all nine request types for the first three incidents (27 total).
            if(n<3) {
                // Use an enhanced for loop to visit each RequestType in the collection or enum values.
                for(RequestType type:RequestType.values()) {
                    // Retrieve the seeded specialist account by its role.
                    Account from=roles.get(type.from),to=roles.get(type.to);
                    // Send the configured request type between its assigned specialist accounts.
                    WorkRequest r=s.send(from,i,to,type,"Simulated "+type.name().toLowerCase(Locale.ROOT).replace('_',' ') +" request.");
                    // Give selected seeded requests different lifecycle states for reporting.
                    if(n==0||n==1&&type.ordinal()<4||n==2&&type.ordinal()<2) {
                        // Enforce the permitted request lifecycle and record update notes.
                        s.transition(to,r,Status.ACCEPTED,"Assigned");
                        // Enforce the permitted request lifecycle and record update notes.
                        s.transition(to,r,Status.IN_PROGRESS,"Review underway");
                        // Complete selected requests for the first two incidents to create mixed reporting states.
                        if(n==0||n==1)s.transition(to,r,Status.COMPLETED,"Synthetic review complete");
                    }
                }
                // Close the first incident after its simulated compliance review is finished.
                if(n==0)s.close(roles.get(Role.COMPLIANCE),i);
            }
        }
        // Append an audit event recording configuration generated (.
        s.audit(root,"Configuration generated ("+(offline?"offline fixture":"Java Faker")+")");
        // Return the completed model to the caller.
        return m;
    }
}
