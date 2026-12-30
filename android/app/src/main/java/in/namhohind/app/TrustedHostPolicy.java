package in.namhohind.app;

final class TrustedHostPolicy {
    private TrustedHostPolicy() { }

    static boolean isTrustedHost(String host) {
        if (host == null) return false;
        String normalized = host.toLowerCase(java.util.Locale.ROOT);
        return normalized.equals("namhohind.in") || normalized.equals("www.namhohind.in")
            || normalized.equals("rquiztak-glitch.github.io")
            || normalized.equals("google.com") || normalized.endsWith(".google.com")
            || normalized.equals("gstatic.com") || normalized.endsWith(".gstatic.com")
            || normalized.equals("googleusercontent.com") || normalized.endsWith(".googleusercontent.com")
            || normalized.equals("supabase.co") || normalized.endsWith(".supabase.co");
    }
}
