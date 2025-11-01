package irenly.carhub.domain.ports.out;

import java.util.Map;

public interface TokenProviderPort {
    String createToken(String subject, Map<String, Object> claims);
    String createRefreshToken(String subject, Map<String, Object> claims);
    boolean isValid(String token);
    String getSubject(String token);
    <T> T getClaim(String token, String claimName, Class<T> claimClass);
    boolean isRefreshToken(String token);
}


