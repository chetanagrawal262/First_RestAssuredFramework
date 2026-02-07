package api.auth;

import api.endpoints.GenerateClientToken;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;


public class TokenManager {
    private static class TokenRecord {
        final String token;
        final long expiresAtEpochMs;
        TokenRecord(String token, long ttlSeconds) {
            this.token = token;
            this.expiresAtEpochMs = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(ttlSeconds);
        }
        boolean isExpired() { return System.currentTimeMillis() >= expiresAtEpochMs; }
    }

    private static final ConcurrentHashMap<String, TokenRecord> CACHE = new ConcurrentHashMap<>();

    //Token is generated per client
    public static synchronized String getToken(String clientEnv, String clientName, String baseUrl,
                                               String username, String password) {
        TokenRecord rec = CACHE.get(clientEnv);
        if (rec != null && !rec.isExpired()) {
            return rec.token;
        }
        GenerateClientToken.TokenResponse tr = GenerateClientToken.generateToken(baseUrl, clientName, username, password);
        long ttl = tr.expiresInSeconds > 0 ? tr.expiresInSeconds : 55 * 60; // fallback TTL ~55m
        CACHE.put(clientEnv, new TokenRecord(tr.accessToken, ttl));
        return tr.accessToken;
    }
}
