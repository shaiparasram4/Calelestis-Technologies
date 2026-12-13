/*
 * Calelestis Technologies | Global Security Operations System
 * Student / project owner: Shai Rashada-Parasram
 * Northeastern University | INFO 5100 Final Project
 */
// Place this source file in the shared com.calelestis Java package.
package com.calelestis;
// Import cryptographic random generation, digest comparison and security exceptions.
import java.security.*;
// Use array operations, including clearing password characters.
import java.util.Arrays;
// Create the password key derivation implementation.
import javax.crypto.SecretKeyFactory;
// Describe the password, salt, iteration count and key length.
import javax.crypto.spec.PBEKeySpec;
// Group the password policy, derivation and verification utilities.
public final class Security {
    // Prevent creation of instances of the static security utility.
    private Security() {
    }
    // Enforce the demo password length and character rules.
    public static void validatePassword(char[] p) {
        // Reject invalid input or access: Password must have 12-128 characters.
        if(p==null||p.length<12||p.length>128)throw new IllegalArgumentException("Password must have 12-128 characters.");
        // Initialize flags for the four required character categories.
        boolean upper=false,lower=false,digit=false,symbol=false;
        // Use an enhanced for loop to visit each char in the collection or enum values.
        for(char c:p) {
            // Remember whether any uppercase character has been found.
            upper|=Character.isUpperCase(c);
            // Remember whether any lowercase character has been found.
            lower|=Character.isLowerCase(c);
            // Remember whether any numeric character has been found.
            digit|=Character.isDigit(c);
            // Remember whether any non-whitespace symbol has been found.
            symbol|=!Character.isLetterOrDigit(c)&&!Character.isWhitespace(c);
        }
        // Reject invalid input or access: Use upper/lowercase, a number and a symbol.
        if(!(upper&&lower&&digit&&symbol))throw new IllegalArgumentException("Use upper/lowercase, a number and a symbol.");
    }
    // Derive a salted PBKDF2-HMAC-SHA256 password hash.
    private static byte[] derive(char[] p,byte[] salt) {
        // Configure PBKDF2 with 600,000 iterations and a 256-bit derived key.
        PBEKeySpec spec=new PBEKeySpec(p,salt,600000,256);
        // Attempt the following operation; exceptions are handled by the matching catch or finally block.
        try {
            // Derive the salted password hash using PBKDF2-HMAC-SHA256.
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        }
        // Handle GeneralSecurityException raised by the preceding operation.
        catch(GeneralSecurityException e) {
            // Stop this operation and report Password hashing unavailable.
            throw new IllegalStateException("Password hashing unavailable",e);
        }
        // Run cleanup even if the preceding operation fails.
        finally {
            // Clear the password copy held by the key specification.
            spec.clearPassword();
        }
    }
    // Validate and hash a new password using a random salt.
    public static void setPassword(Model.Account a,char[] p) {
        // Attempt the following operation; exceptions are handled by the matching catch or finally block.
        try {
            // Check password length and complexity before deriving the hash.
            validatePassword(p);
            // Allocate a 16-byte salt for this password.
            byte[] salt=new byte[16];
            // Fill the salt using a cryptographically secure random generator.
            new SecureRandom().nextBytes(salt);
            // Save the derived hash rather than the original password.
            a.hash=derive(p,salt);
            // Save the salt so the same hash can be derived at login.
            a.salt=salt;
        }
        // Run cleanup even if the preceding operation fails.
        finally {
            // Overwrite the password character array rather than retaining its contents.
            if(p!=null)Arrays.fill(p,'\0');
        }
    }
    // Check an active account against the supplied password.
    public static boolean verify(Model.Account a,char[] p) {
        // Attempt the following operation; exceptions are handled by the matching catch or finally block.
        try {
            // Require an active account and compare the stored hash with a newly derived hash.
            return a!=null&&a.active&&p!=null&&MessageDigest.isEqual(a.hash,derive(p,a.salt));
        }
        // Run cleanup even if the preceding operation fails.
        finally {
            // Overwrite the password character array rather than retaining its contents.
            if(p!=null)Arrays.fill(p,'\0');
        }
    }
}
