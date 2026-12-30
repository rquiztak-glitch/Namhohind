package in.namhohind.app;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TrustedHostPolicyTest {
    @Test public void acceptsExactTrustedHosts() {
        assertTrue(TrustedHostPolicy.isTrustedHost("namhohind.in"));
        assertTrue(TrustedHostPolicy.isTrustedHost("www.namhohind.in"));
        assertTrue(TrustedHostPolicy.isTrustedHost("rquiztak-glitch.github.io"));
        assertTrue(TrustedHostPolicy.isTrustedHost("supabase.co"));
    }

    @Test public void acceptsTrustedProviderSubdomains() {
        assertTrue(TrustedHostPolicy.isTrustedHost("accounts.google.com"));
        assertTrue(TrustedHostPolicy.isTrustedHost("cdn.gstatic.com"));
        assertTrue(TrustedHostPolicy.isTrustedHost("project.supabase.co"));
    }

    @Test public void rejectsLookalikeAndUntrustedHosts() {
        assertFalse(TrustedHostPolicy.isTrustedHost(null));
        assertFalse(TrustedHostPolicy.isTrustedHost(""));
        assertFalse(TrustedHostPolicy.isTrustedHost("namhohind.in.attacker.example"));
        assertFalse(TrustedHostPolicy.isTrustedHost("fakegoogle.com"));
        assertFalse(TrustedHostPolicy.isTrustedHost("evil.supabase.co.attacker.example"));
        assertFalse(TrustedHostPolicy.isTrustedHost("example.com"));
    }

    @Test public void normalizesHostCase() {
        assertTrue(TrustedHostPolicy.isTrustedHost("ACCOUNTS.GOOGLE.COM"));
    }
}
