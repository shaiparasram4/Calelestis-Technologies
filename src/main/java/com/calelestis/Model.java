/*
 * Calelestis Technologies | Global Security Operations System
 * Student / project owner: Shai Rashada-Parasram
 * Northeastern University | INFO 5100 Final Project
 */
// Place this source file in the shared com.calelestis Java package.
package com.calelestis;
// Allow model objects to be serialized for persistence.
import java.io.Serializable;
// Use UTC timestamps for creation, audit and request updates.
import java.time.Instant;
// Import collections, UUIDs, locale and utility classes.
import java.util.*;
/** Domain model: one network, multiple enterprises and organizations. */
// Define the serializable root domain model and its nested types.
public final class Model implements Serializable {
    // Declare a fixed serialization version for the root model.
    private static final long serialVersionUID = 1L;
    // Define the fixed set of role values used by the model.
    public enum Role {
        // Register the System administrator role at organization index -1, the Enterprise administrator role at organization index -1.
        SYSTEM_ADMIN("System administrator",-1), ENTERPRISE_ADMIN("Enterprise administrator",-1),
        // Register the SOC analyst role at organization index 0, the Incident manager role at organization index 0, the IT recovery engineer role at organization index 1.
        SOC_ANALYST("SOC analyst",0), INCIDENT_MANAGER("Incident manager",0), RECOVERY_ENGINEER("IT recovery engineer",1),
        // Register the Threat intelligence analyst role at organization index 2, the Malware analyst role at organization index 2, the Digital forensics investigator role at organization index 3.
        THREAT_ANALYST("Threat intelligence analyst",2), MALWARE_ANALYST("Malware analyst",2), FORENSICS("Digital forensics investigator",3),
        // Register the Incident response coordinator role at organization index 4, the Compliance officer role at organization index 5.
        RESPONSE_COORDINATOR("Incident response coordinator",4), COMPLIANCE("Compliance officer",5),
        // Register the Cloud security engineer role at organization index 6, the Backup engineer role at organization index 7.
        CLOUD_ENGINEER("Cloud security engineer",6), BACKUP_ENGINEER("Backup engineer",7);
        // Store the readable role label.
        public final String label;
        // Store the organization index used by seed data; negative values identify admins.
        public final int seedOrg;
        // Store a role label and its seed organization index.
        Role(String label,int seedOrg) {
            // Initialize this object’s label field from the constructor argument.
            this.label=label;
            // Initialize this object’s seed org field from the constructor argument.
            this.seedOrg=seedOrg;
        }
        // Require an administrator authorized for the enterprise.
        public boolean admin() {
            // Return true only for administrator roles, whose seed index is negative.
            return seedOrg<0;
        }
        // Override Object.toString to provide a readable display label instead of an object reference.
        @Override public String toString() {
            // Return the readable label to the caller.
            return label;
        }
    }
    // Define the fixed set of status values used by the model.
    public enum Status {
        // List the allowed request lifecycle states.
        OPEN, ACCEPTED, IN_PROGRESS, COMPLETED, CANCELLED
    }
    // Define the fixed set of severity values used by the model.
    public enum Severity {
        // List the allowed risk severity categories.
        LOW, MEDIUM, HIGH, CRITICAL
    }
    // Define the fixed set of request type values used by the model.
    public enum RequestType {
        // Route triage from soc analyst to incident manager.
        TRIAGE(Role.SOC_ANALYST,Role.INCIDENT_MANAGER),
        // Route threat review from incident manager to threat analyst.
        THREAT_REVIEW(Role.INCIDENT_MANAGER,Role.THREAT_ANALYST),
        // Route malware review from threat analyst to malware analyst.
        MALWARE_REVIEW(Role.THREAT_ANALYST,Role.MALWARE_ANALYST),
        // Route evidence review from malware analyst to forensics.
        EVIDENCE_REVIEW(Role.MALWARE_ANALYST,Role.FORENSICS),
        // Route response plan from forensics to response coordinator.
        RESPONSE_PLAN(Role.FORENSICS,Role.RESPONSE_COORDINATOR),
        // Route system recovery from response coordinator to recovery engineer.
        SYSTEM_RECOVERY(Role.RESPONSE_COORDINATOR,Role.RECOVERY_ENGINEER),
        // Route cloud containment from response coordinator to cloud engineer.
        CLOUD_CONTAINMENT(Role.RESPONSE_COORDINATOR,Role.CLOUD_ENGINEER),
        // Route backup validation from cloud engineer to backup engineer.
        BACKUP_VALIDATION(Role.CLOUD_ENGINEER,Role.BACKUP_ENGINEER),
        // Route compliance review from recovery engineer to compliance.
        COMPLIANCE_REVIEW(Role.RECOVERY_ENGINEER,Role.COMPLIANCE);
        // Store the only authorized sender and recipient roles for this request type.
        public final Role from,to;
        // Bind a work request type to its permitted sender and recipient roles.
        RequestType(Role from,Role to) {
            // Initialize this object’s from field from the constructor argument.
            this.from=from;
            // Initialize this object’s to field from the constructor argument.
            this.to=to;
        }
    }
    // Generate a unique UUID for a model object.
    public static String id() {
        // Generate a random UUID and convert it to a string for record identity.
        return UUID.randomUUID().toString();
    }
    // Represent the root international network.
    public static final class Network implements Serializable {
        // Assign a unique UUID to this domain object.
        public final String id=Model.id();
        // Give the single root network a fixed display name.
        public final String name="Calelestis Global Security Network";
        // Initialize the enterprises collection as an ArrayList of related objects.
        public final List<Enterprise> enterprises=new ArrayList<>();
    }
    // Represent a partner enterprise and its organizations.
    public static final class Enterprise implements Serializable {
        // Assign a unique UUID to this domain object.
        public final String id=Model.id();
        // Declare the name, country fields.
        public String name,country;
        // Initialize the organizations collection as an ArrayList of related objects.
        public final List<Organization> organizations=new ArrayList<>();
        // Represent a partner enterprise and its organizations.
        public Enterprise(String name,String country) {
            // Initialize this object’s name field from the constructor argument.
            this.name=name;
            // Initialize this object’s country field from the constructor argument.
            this.country=country;
        }
        // Override Object.toString to provide a readable display label instead of an object reference.
        @Override public String toString() {
            // Display the enterprise name followed by its country.
            return name+" / "+country;
        }
    }
    // Represent a department belonging to one enterprise.
    public static final class Organization implements Serializable {
        // Assign a unique UUID to this domain object.
        public final String id=Model.id();
        // Declare the enterprise id field.
        public final String enterpriseId;
        // Declare the name field.
        public String name;
        // Represent a department belonging to one enterprise.
        public Organization(String enterpriseId,String name) {
            // Initialize this object’s enterprise id field from the constructor argument.
            this.enterpriseId=enterpriseId;
            // Initialize this object’s name field from the constructor argument.
            this.name=name;
        }
        // Override Object.toString to provide a readable display label instead of an object reference.
        @Override public String toString() {
            // Return the stored name to the caller.
            return name;
        }
    }
    // Represent a user identity, credentials and assigned role.
    public static final class Account implements Serializable {
        // Assign a unique UUID to this domain object.
        public final String id=Model.id();
        // Declare the username, name, email, enterprise id, org id fields.
        public String username,name,email,enterpriseId,orgId;
        // Declare the age field.
        public int age;
        // Declare the role field.
        public Role role;
        // Keep the random password salt and derived hash, never the plaintext password.
        public byte[] salt,hash;
        // Initialize newly created user accounts as active.
        public boolean active=true;
        // Represent a user identity, credentials and assigned role.
        public Account(String username,String name,String email,int age,Role role,String enterpriseId,String orgId) {
            // Initialize this object’s username field from the constructor argument.
            this.username=username;
            // Initialize this object’s name field from the constructor argument.
            this.name=name;
            // Initialize this object’s email field from the constructor argument.
            this.email=email;
            // Initialize this object’s age field from the constructor argument.
            this.age=age;
            // Initialize this object’s role field from the constructor argument.
            this.role=role;
            // Initialize this object’s enterprise id field from the constructor argument.
            this.enterpriseId=enterpriseId;
            // Initialize this object’s org id field from the constructor argument.
            this.orgId=orgId;
        }
        // Override Object.toString to provide a readable display label instead of an object reference.
        @Override public String toString() {
            // Display the user’s name, username and role together.
            return name+" ("+username+", "+role+")";
        }
    }
    // Represent a security incident and its risk attributes.
    public static final class Incident implements Serializable {
        // Assign a unique UUID to this domain object.
        public final String id=Model.id();
        // Declare the title, category, description, owner id fields.
        public String title,category,description,ownerId;
        // Store the two 1–5 risk inputs as integers.
        public int impact,likelihood;
        // Track whether the incident has been closed (false by default).
        public boolean closed;
        // Capture the creation timestamp once when the object is constructed.
        public final Instant created=Instant.now();
        // Represent a security incident and its risk attributes.
        public Incident(String title,String category,String description,String ownerId,int impact,int likelihood) {
            // Initialize this object’s title field from the constructor argument.
            this.title=title;
            // Initialize this object’s category field from the constructor argument.
            this.category=category;
            // Initialize this object’s description field from the constructor argument.
            this.description=description;
            // Initialize this object’s owner id field from the constructor argument.
            this.ownerId=ownerId;
            // Initialize this object’s impact field from the constructor argument.
            this.impact=impact;
            // Initialize this object’s likelihood field from the constructor argument.
            this.likelihood=likelihood;
        }
        // Convert impact times likelihood into a severity category.
        public Severity severity() {
            // Calculate the rule-based risk score by multiplying the two inputs.
            int s=impact*likelihood;
            // Classify scores of 20+ as critical, 12+ as high, 5+ as medium, otherwise low.
            return s>=20?Severity.CRITICAL:s>=12?Severity.HIGH:s>=5?Severity.MEDIUM:Severity.LOW;
        }
        // Override Object.toString to provide a readable display label instead of an object reference.
        @Override public String toString() {
            // Display the incident title and the first eight characters of its UUID.
            return title+" ["+id.substring(0,8)+"]";
        }
    }
    // Represent a routed task and its lifecycle history.
    public static final class WorkRequest implements Serializable {
        // Generate a unique request ID and store links to the incident, sender and recipient.
        public final String id=Model.id(),incidentId,senderId,recipientId;
        // Declare the type field.
        public final RequestType type;
        // Declare the notes field.
        public String notes;
        // Initialize every new work request in the OPEN state.
        public Status status=Status.OPEN;
        // Capture the creation timestamp once when the object is constructed.
        public final Instant created=Instant.now();
        // Initially set the last-update time to the creation timestamp.
        public Instant updated=created;
        // Represent a routed task and its lifecycle history.
        public WorkRequest(String incidentId,String senderId,String recipientId,RequestType type,String notes) {
            // Initialize this object’s incident id field from the constructor argument.
            this.incidentId=incidentId;
            // Initialize this object’s sender id field from the constructor argument.
            this.senderId=senderId;
            // Initialize this object’s recipient id field from the constructor argument.
            this.recipientId=recipientId;
            // Initialize this object’s type field from the constructor argument.
            this.type=type;
            // Initialize this object’s notes field from the constructor argument.
            this.notes=notes;
        }
    }
    // Initialize the network as the single root network.
    public final Network network=new Network();
    // Initialize the accounts collection as an ArrayList of related objects.
    public final List<Account> accounts=new ArrayList<>();
    // Initialize the incidents collection as an ArrayList of related objects.
    public final List<Incident> incidents=new ArrayList<>();
    // Initialize the requests collection as an ArrayList of related objects.
    public final List<WorkRequest> requests=new ArrayList<>();
    // Initialize the audit collection as an ArrayList of related objects.
    public final List<String> audit=new ArrayList<>();
    // Look up an account by its unique ID.
    public Account account(String id) {
        // Search or filter the collection using the stated predicate; return null if no matching ID exists.
        return accounts.stream().filter(a->a.id.equals(id)).findFirst().orElse(null);
    }
    // Look up an enterprise by its unique ID.
    public Enterprise enterprise(String id) {
        // Search or filter the collection using the stated predicate; return null if no matching ID exists.
        return network.enterprises.stream().filter(e->e.id.equals(id)).findFirst().orElse(null);
    }
    // Search all enterprises for an organization ID.
    public Organization organization(String id) {
        // Search or filter the collection using the stated predicate; return null if no matching ID exists.
        return network.enterprises.stream().flatMap(e->e.organizations.stream()).filter(o->o.id.equals(id)).findFirst().orElse(null);
    }
    // Look up an incident by its unique ID.
    public Incident incident(String id) {
        // Search or filter the collection using the stated predicate; return null if no matching ID exists.
        return incidents.stream().filter(i->i.id.equals(id)).findFirst().orElse(null);
    }
    // Resolve an enterprise name or the global fallback.
    public String enterpriseName(String id) {
        // Find the enterprise associated with the supplied identifier.
        Enterprise e=enterprise(id);
        // Return the stored name when present, otherwise the fallback label.
        return e==null?"Global":e.name;
    }
    // Resolve an organization name or the administration fallback.
    public String orgName(String id) {
        // Find the department associated with the supplied identifier.
        Organization o=organization(id);
        // Return the stored name when present, otherwise the fallback label.
        return o==null?"Administration":o.name;
    }
}
