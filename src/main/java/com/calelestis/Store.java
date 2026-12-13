/*
 * Calelestis Technologies | Global Security Operations System
 * Student / project owner: Shai Rashada-Parasram
 * Northeastern University | INFO 5100 Final Project
 */
// Place this source file in the shared com.calelestis Java package.
package com.calelestis;
// Import object streams and I/O exception types.
import java.io.*;
// Use paths and file operations for local storage and reports.
import java.nio.file.*;
/** Local application-owned snapshot. Never import untrusted serialized files. */
// Manage local serialized snapshots.
public final class Store {
    // Store the location of the application-owned snapshot.
    private final Path path;
    // Remember the local snapshot path.
    public Store(Path path) {
        // Initialize this object’s path field from the constructor argument.
        this.path=path;
    }
    // Read a filtered local snapshot if one exists.
    public Model load() throws IOException,ClassNotFoundException {
        // Return null when no saved snapshot exists so startup can seed a fresh model.
        if(!Files.exists(path))return null;
        // Open the object stream with try-with-resources so it closes automatically.
        try(ObjectInputStream in=new ObjectInputStream(Files.newInputStream(path))) {
            // Restrict deserialization to permitted model and Java base classes and limit depth, references and bytes.
            in.setObjectInputFilter(ObjectInputFilter.Config.createFilter("maxdepth=30;maxrefs=200000;maxbytes=20000000;com.calelestis.Model$*;com.calelestis.Model;java.base/*;!*"));
            // Deserialize the saved object and cast it to the root Model type.
            return (Model)in.readObject();
        }
    }
    // Save the model using a temporary snapshot file.
    public void save(Model model) throws IOException {
        // Create the parent storage directory if needed.
        Files.createDirectories(path.toAbsolutePath().getParent());
        // Write to a temporary sibling file before replacing the existing snapshot.
        Path temp=path.resolveSibling(path.getFileName()+".tmp");
        // Open the object stream with try-with-resources so it closes automatically.
        try(ObjectOutputStream out=new ObjectOutputStream(Files.newOutputStream(temp))) {
            // Serialize the entire model and its related records to the temporary file.
            out.writeObject(model);
        }
        // Attempt the following operation; exceptions are handled by the matching catch or finally block.
        try {
            // Atomically replace the previous snapshot when the file system supports it.
            Files.move(temp,path,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);
        }
        // Handle AtomicMoveNotSupportedException raised by the preceding operation.
        catch(AtomicMoveNotSupportedException e) {
            // Fall back to a regular replacement when atomic moves are unsupported.
            Files.move(temp,path,StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
