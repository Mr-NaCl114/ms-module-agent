package com.lods.agent.infrastructure.security;

import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.infrastructure.config.AgentProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.List;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class ProviderEndpointPolicy {

    private final AgentProperties properties;

    public String validateAndNormalize(String rawBaseUrl) {
        if (rawBaseUrl == null || rawBaseUrl.isBlank()) {
            throw new AgentException(AgentErrorCode.PROVIDER_URL_INVALID);
        }
        URI uri;
        try {
            uri = URI.create(rawBaseUrl.trim());
        } catch (IllegalArgumentException ex) {
            throw new AgentException(AgentErrorCode.PROVIDER_URL_INVALID, ex);
        }
        boolean testHttp = properties.getProvider().isAllowHttpForTests()
                && "http".equalsIgnoreCase(uri.getScheme());
        if (!"https".equalsIgnoreCase(uri.getScheme()) && !testHttp) {
            throw new AgentException(AgentErrorCode.PROVIDER_URL_INSECURE);
        }
        if (uri.getHost() == null || uri.getUserInfo() != null || uri.getQuery() != null || uri.getFragment() != null) {
            throw new AgentException(AgentErrorCode.PROVIDER_URL_INVALID);
        }
        String path = uri.getPath() == null ? "" : uri.getPath();
        String normalizedPath = path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
        if (!normalizedPath.endsWith("/v1")) {
            throw new AgentException(AgentErrorCode.PROVIDER_URL_INVALID);
        }
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        if (!hostAllowed(host)) {
            throw new AgentException(AgentErrorCode.PROVIDER_HOST_NOT_ALLOWED);
        }
        if (properties.getProvider().isEnforcePrivateIpBlock()) {
            validateResolvedAddresses(host, testHttp);
        }
        String normalized = uri.getScheme().toLowerCase(Locale.ROOT) + "://" + host;
        if (uri.getPort() > 0) {
            normalized += ":" + uri.getPort();
        }
        return normalized + normalizedPath;
    }

    private boolean hostAllowed(String host) {
        List<String> allowed = properties.getProvider().getAllowedHosts();
        if (allowed == null || allowed.isEmpty()) {
            return false;
        }
        for (String candidate : allowed) {
            String value = candidate == null ? "" : candidate.trim().toLowerCase(Locale.ROOT);
            if (value.isEmpty()) {
                continue;
            }
            if (value.startsWith("*.")) {
                String suffix = value.substring(1);
                if (host.endsWith(suffix) && host.length() > suffix.length()) {
                    return true;
                }
            } else if (host.equals(value)) {
                return true;
            }
        }
        return false;
    }

    private void validateResolvedAddresses(String host, boolean allowLoopbackForTests) {
        try {
            for (InetAddress address : InetAddress.getAllByName(host)) {
                if (allowLoopbackForTests && address.isLoopbackAddress()) {
                    continue;
                }
                if (address.isAnyLocalAddress()
                        || address.isLoopbackAddress()
                        || address.isLinkLocalAddress()
                        || address.isSiteLocalAddress()
                        || address.isMulticastAddress()) {
                    throw new AgentException(AgentErrorCode.PROVIDER_HOST_FORBIDDEN);
                }
            }
        } catch (UnknownHostException ex) {
            throw new AgentException(AgentErrorCode.PROVIDER_HOST_UNRESOLVED, ex);
        }
    }
}
