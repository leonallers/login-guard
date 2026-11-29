package de.leonallers.loginguard.api;

/**
 * Block status of an IP.
 *
 * @param ip      the IP as sent by the client
 * @param blocked whether the IP is currently blocked
 */
public record IpStatusResponse(String ip, boolean blocked) {
}
