package notification_service.security;
public final class TenantContext {
    private static final ThreadLocal<String> CURRENT = new ThreadLocal<>();
    private TenantContext() {}
    public static String current() { return CURRENT.get() == null ? "local" : CURRENT.get(); }
    static void set(String tenant) { CURRENT.set(tenant); }
    static void clear() { CURRENT.remove(); }
    public static String hash(String value) {
        try { return java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8))); }
        catch (java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}
