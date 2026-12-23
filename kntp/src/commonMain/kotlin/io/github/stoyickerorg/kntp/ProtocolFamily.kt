// Modified for kntp from TIDAL NetworkTime.
package io.github.stoyickerorg.kntp

/**
 * A designation of protocol families to discriminate resolved addresses on.
 */
enum class ProtocolFamily {
  /**
   * IPv4.
   */
  INET,

  /**
   * IPv6.
   */
  INET6,
}
