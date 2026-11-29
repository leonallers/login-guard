package de.leonallers.loginguard.service;

import java.net.InetAddress;

public final class IpAddresses {

    private IpAddresses() {

    }

    /**
     * Normalizes an IP address literal to a canonical string representation.
     * <p>
     * Every IP is normalized before it is stored or compared, so that different notations of the same address (e.g.
     * {@code 2001:db8::1} and {@code 2001:0db8:0:0:0:0:0:1}) are treated as one. Without this, an attacker could evade
     * detection by varying the notation.
     * <p>
     * Uses {@link InetAddress#ofLiteral(String)} on purpose instead of {@link InetAddress#getByName(String)}: it only
     * accepts IP literals and never performs a DNS lookup.
     *
     * @param ip an IPv4 or IPv6 address literal
     *
     * @return the canonical representation of the address
     *
     * @throws IllegalArgumentException if {@code ip} is not a valid IP literal
     */
    public static String normalize(String ip) {
        return InetAddress.ofLiteral(ip).getHostAddress();
    }

}
