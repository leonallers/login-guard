package de.leonallers.loginguard.service;

import java.net.InetAddress;

/**
 * Utility methods for parsing and normalizing IP addresses.
 * <p>
 * All services use these methods so that IPs are parsed and compared consistently in one place.
 */
public final class IpAddresses {

    private IpAddresses() {
        // Utility class, not meant to be instantiated
    }

    /**
     * Normalizes an IP address literal to a canonical string representation.
     * <p>
     * Every IP is normalized before it is stored or compared, so that different notations of the same address (e.g.
     * {@code 2001:db8::1} and {@code 2001:0db8:0:0:0:0:0:1}) are treated as one. Without this, an attacker could evade
     * detection by varying the notation.
     *
     * @param ip an IPv4 or IPv6 address literal
     *
     * @return the canonical representation of the address
     *
     * @throws IllegalArgumentException if {@code ip} is not a valid IP literal
     * @see #parse(String)
     */
    public static String normalize(String ip) {
        return parse(ip).getHostAddress();
    }

    /**
     * Parses an IP address literal into an {@link InetAddress}.
     * <p>
     * Uses {@link InetAddress#ofLiteral(String)} on purpose instead of {@link InetAddress#getByName(String)}: it only
     * accepts IP literals and never performs a DNS lookup. Passing a hostname therefore fails instead of triggering
     * network requests.
     *
     * @param ip an IPv4 or IPv6 address literal
     *
     * @return the parsed address
     *
     * @throws IllegalArgumentException if {@code ip} is not a valid IP literal
     */
    public static InetAddress parse(String ip) {
        return InetAddress.ofLiteral(ip);
    }

}
