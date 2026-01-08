package cortex.order.edaApi.security;


import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import java.util.Arrays;
import java.util.List;  

public class UserGroupEvaluator {

    public boolean check(Authentication auth, List<String> groups) {
        if (!(auth.getPrincipal() instanceof Jwt jwt)) return false;

        String claim = jwt.getClaimAsString("auth");
        if (claim == null) return false;

        List<String> userGroups = Arrays.stream(claim.split(","))
                .map(String::trim)
                .toList();

        return userGroups.stream().anyMatch(groups::contains);
    }
}

