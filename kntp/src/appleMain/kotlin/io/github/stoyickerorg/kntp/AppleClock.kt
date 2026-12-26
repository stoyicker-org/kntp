package io.github.stoyickerorg.kntp

import kotlin.native.ObjCName
import kotlin.time.Duration.Companion.milliseconds

/**
 * Bridges server configuration for Swift and Objective-C callers. Exporting NTPServer directly
 * would expose Kotlin's internal Duration encoding as Long parameters. This adapter accepts
 * milliseconds and converts them to Duration before constructing the server.
 */
@ObjCName("NTPServer")
class AppleNTPServer(
  hostName: String,
  queryConnectTimeoutMs: Long,
  queryReadTimeoutMs: Long,
  protocolFamilies: Array<ProtocolFamily>,
  queriesPerResolvedAddress: Int,
  waitBetweenResolvedAddressQueriesMs: Long,
  ntpVersion: NTPVersion,
  maxRootDelayMs: Long,
  maxRootDispersionMs: Long,
  dnsResolutionTimeoutMs: Long,
) {
  internal val server = NTPServer(
    hostName,
    queryConnectTimeoutMs.milliseconds,
    queryReadTimeoutMs.milliseconds,
    *protocolFamilies,
    queriesPerResolvedAddress = queriesPerResolvedAddress,
    waitBetweenResolvedAddressQueries = waitBetweenResolvedAddressQueriesMs.milliseconds,
    ntpVersion = ntpVersion,
    maxRootDelay = maxRootDelayMs.milliseconds,
    maxRootDispersion = maxRootDispersionMs.milliseconds,
    dnsResolutionTimeout = dnsResolutionTimeoutMs.milliseconds,
  )
}

@ObjCName("SNTPClient")
class AppleSNTPClient(
  ntpServers: Array<AppleNTPServer>,
  synchronizationIntervalMs: Long,
  backupFilePath: String?,
) {
  internal val client = SNTPClient(
    *ntpServers.map { it.server }.toTypedArray(),
    synchronizationInterval = synchronizationIntervalMs.milliseconds,
    backupFilePath = backupFilePath,
  )

  val currentEpochTimeMs: Long? get() = client.currentEpochTime?.inWholeMilliseconds

  suspend fun epochTimeMs(): Long = client.epochTime().inWholeMilliseconds

  fun enableSynchronization() = client.enableSynchronization()

  fun disableSynchronization() = client.disableSynchronization()
}
