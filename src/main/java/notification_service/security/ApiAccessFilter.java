package notification_service.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class ApiAccessFilter extends OncePerRequestFilter {
    private final StringRedisTemplate redis;
    private final Map<String,String> keys = new HashMap<>();
    private final long limit;
    private final boolean rateEnabled;
    private final boolean authEnabled;
    private static final DefaultRedisScript<Long> BUCKET = new DefaultRedisScript<>(
        "local t=redis.call('TIME'); local now=t[1]*1000+math.floor(t[2]/1000); local v=redis.call('HMGET',KEYS[1],'tokens','time'); local cap=tonumber(ARGV[1]); local tokens=math.min(cap,(tonumber(v[1]) or cap)+math.max(0,now-(tonumber(v[2]) or now))*cap/60000); local ok=0; if tokens>=1 then tokens=tokens-1; ok=1 end; redis.call('HSET',KEYS[1],'tokens',tokens,'time',now); redis.call('PEXPIRE',KEYS[1],120000); return ok", Long.class);
    public ApiAccessFilter(StringRedisTemplate redis, @Value("${notification.auth.keys:}") String configured,
            @Value("${notification.auth.enabled:true}") boolean authEnabled,
            @Value("${notification.rate.enabled:true}") boolean rateEnabled,
            @Value("${notification.rate.per-minute:100}") long limit) {
        this.redis=redis; this.limit=limit; this.rateEnabled=rateEnabled; this.authEnabled=authEnabled;
        if (limit < 1) throw new IllegalArgumentException("Rate limit must be positive");
        for (String entry : configured.split(",")) {
            if (entry.isBlank()) continue;
            String[] pair=entry.split(":",2);
            if (pair.length!=2 || !pair[0].matches("[a-zA-Z0-9_-]{1,64}") || pair[1].length()<32) throw new IllegalArgumentException("Invalid tenant key configuration");
            if (keys.put(TenantContext.hash(pair[1]),pair[0]) != null) throw new IllegalArgumentException("Duplicate API key");
        }
        if (authEnabled && keys.isEmpty()) throw new IllegalArgumentException("Configure NOTIFICATION_API_KEYS");
    }
    @Override protected boolean shouldNotFilter(HttpServletRequest request) { return !request.getServletPath().startsWith("/api/"); }
    @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain) throws ServletException,IOException {
        String key=request.getHeader("X-API-Key");
        String tenant=authEnabled ? (key==null?null:keys.get(TenantContext.hash(key))) : "local";
        if (tenant==null) { response.sendError(401); return; }
        if (rateEnabled) {
            Long allowed;
            try { allowed=redis.execute(BUCKET,List.of("notification:rate:"+tenant),Long.toString(limit)); }
            catch (RuntimeException ex) { response.sendError(503,"Rate limiter unavailable"); return; }
            if (!Long.valueOf(1).equals(allowed)) { response.setHeader("Retry-After","1"); response.sendError(429); return; }
        }
        TenantContext.set(tenant);
        try { chain.doFilter(request,response); } finally { TenantContext.clear(); }
    }
}
