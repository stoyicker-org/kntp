package io.github.stoyickerorg.kntp

import kotlin.native.ObjCName
import kotlin.time.Duration.Companion.milliseconds

// Duration is an inline class. Its encoded Long is not a count of milliseconds.
@ObjCName("NTPServer")
class AppleServer(
  val hostName: String,
  val queryConnectTimeoutMs: Long = 5_000,
  val queryReadTimeoutMs: Long = 5_000,
  val protocolFamilies: Array<ProtocolFamily> = arrayOf(ProtocolFamily.INET),
  val queriesPerResolvedAddress: Int = 3,
  val waitBetweenResolvedAddressQueriesMs: Long = 2_000,
  val ntpVersion: NTPVersion = NTPVersion.FOUR,
  val maxRootDelayMs: Long = Long.MAX_VALUE,
  val maxRootDispersionMs: Long = Long.MAX_VALUE,
  val dnsResolutionTimeoutMs: Long = 30_000,
) {
  internal fun server() = NTPServer(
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

  companion object {
    fun withDefaults(hostName: String) = AppleServer(hostName)
  }
}

@ObjCName("SNTPClient")
class AppleClient(
  val ntpServers: Array<AppleServer>,
  val synchronizationIntervalMs: Long,
  val backupFilePath: String?,
) {
  internal val client = SNTPClient(
    *ntpServers.map { it.server() }.toTypedArray(),
    synchronizationInterval = synchronizationIntervalMs.milliseconds,
    backupFilePath = backupFilePath,
  )

  val epochTimeOrNullMs: Long? get() = client.epochTimeOrNull?.inWholeMilliseconds

  suspend fun epochTimeMs(): Long = client.epochTime().inWholeMilliseconds

  fun enableSynchronization() = client.enableSynchronization()

  fun disableSynchronization() = client.disableSynchronization()

  companion object {
    fun synchronizedClient(
      ntpServers: Array<AppleServer>,
      synchronizationIntervalMs: Long,
      backupFilePath: String?,
    ) = AppleClient(ntpServers, synchronizationIntervalMs, backupFilePath)
      .apply { enableSynchronization() }
  }
}
