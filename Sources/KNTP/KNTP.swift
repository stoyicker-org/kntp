import KNTPMilliseconds

public typealias NTPVersion = KNTPMilliseconds.NTPVersion
public typealias ProtocolFamily = KNTPMilliseconds.ProtocolFamily

@available(iOS 16, tvOS 16, macOS 13, *)
private extension Duration {
    // The native bridge accepts whole milliseconds. Avoid floating-point epoch conversions.
    var wholeMilliseconds: Int64 {
        let (seconds, attoseconds) = components
        let (base, overflow) = seconds.multipliedReportingOverflow(by: 1_000)
        let (value, carry) = base.addingReportingOverflow(attoseconds / 1_000_000_000_000_000)
        if overflow || carry { return seconds < 0 ? .min : .max }
        return value
    }
}

/// A unicast NTP source. A nil root delay or dispersion limit means unlimited.
@available(iOS 16, tvOS 16, macOS 13, *)
public struct NTPServer: Sendable {
    fileprivate let server: KNTPMilliseconds.NTPServer

    public init(
        hostName: String,
        queryConnectTimeout: Duration = .seconds(5),
        queryReadTimeout: Duration = .seconds(5),
        protocolFamilies: [ProtocolFamily] = [.inet],
        queriesPerResolvedAddress: Int = 3,
        waitBetweenResolvedAddressQueries: Duration = .seconds(2),
        ntpVersion: NTPVersion = .four,
        maxRootDelay: Duration? = nil,
        maxRootDispersion: Duration? = nil,
        dnsResolutionTimeout: Duration = .seconds(30)
    ) {
        server = KNTPMilliseconds.NTPServer(
            hostName: hostName,
            queryConnectTimeoutMs: queryConnectTimeout.wholeMilliseconds,
            queryReadTimeoutMs: queryReadTimeout.wholeMilliseconds,
            protocolFamilies: protocolFamilies,
            queriesPerResolvedAddress: queriesPerResolvedAddress,
            waitBetweenResolvedAddressQueriesMs: waitBetweenResolvedAddressQueries.wholeMilliseconds,
            ntpVersion: ntpVersion,
            maxRootDelayMs: maxRootDelay?.wholeMilliseconds ?? .max,
            maxRootDispersionMs: maxRootDispersion?.wholeMilliseconds ?? .max,
            dnsResolutionTimeoutMs: dnsResolutionTimeout.wholeMilliseconds
        )
    }

    public var hostName: String { server.hostName }
    public var queryConnectTimeout: Duration { .milliseconds(server.queryConnectTimeoutMs) }
    public var queryReadTimeout: Duration { .milliseconds(server.queryReadTimeoutMs) }
    public var protocolFamilies: [ProtocolFamily] { server.protocolFamilies }
    public var queriesPerResolvedAddress: Int { server.queriesPerResolvedAddress }
    public var waitBetweenResolvedAddressQueries: Duration {
        .milliseconds(server.waitBetweenResolvedAddressQueriesMs)
    }
    public var ntpVersion: NTPVersion { server.ntpVersion }
    public var maxRootDelay: Duration? {
        server.maxRootDelayMs == .max ? nil : .milliseconds(server.maxRootDelayMs)
    }
    public var maxRootDispersion: Duration? {
        server.maxRootDispersionMs == .max ? nil : .milliseconds(server.maxRootDispersionMs)
    }
    public var dnsResolutionTimeout: Duration { .milliseconds(server.dnsResolutionTimeoutMs) }
}

/// A clock that starts with network synchronization disabled.
@available(iOS 16, tvOS 16, macOS 13, *)
public final class SNTPClient {
    public let ntpServers: [NTPServer]
    private let client: KNTPMilliseconds.SNTPClient

    public init(
        ntpServers: [NTPServer],
        synchronizationInterval: Duration = .seconds(64),
        backupFilePath: String? = nil
    ) {
        precondition(synchronizationInterval >= .milliseconds(1), "Minimum interval is 1 ms")
        self.ntpServers = ntpServers
        client = KNTPMilliseconds.SNTPClient(
            ntpServers: ntpServers.map(\.server),
            synchronizationIntervalMs: synchronizationInterval.wholeMilliseconds,
            backupFilePath: backupFilePath
        )
    }

    public convenience init(
        _ servers: NTPServer...,
        synchronizationInterval: Duration = .seconds(64),
        backupFilePath: String? = nil
    ) {
        self.init(
            ntpServers: servers,
            synchronizationInterval: synchronizationInterval,
            backupFilePath: backupFilePath
        )
    }

    public var synchronizationInterval: Duration { .milliseconds(client.synchronizationIntervalMs) }
    public var backupFilePath: String? { client.backupFilePath }

    /// Time since the Unix epoch, or nil until a clock estimate is available.
    public var epochTimeOrNull: Duration? {
        client.epochTimeOrNullMs.map { .milliseconds($0) }
    }

    /// Waits for the first estimate if necessary and returns time since the Unix epoch.
    public func epochTime() async throws -> Duration {
        .milliseconds(try await client.epochTimeMs())
    }

    public func enableSynchronization() { client.enableSynchronization() }
    public func disableSynchronization() { client.disableSynchronization() }
}

/// Starts polling immediately. The first estimate may still be pending on return.
@available(iOS 16, tvOS 16, macOS 13, *)
public func SynchronizedSNTPClient(
    _ servers: NTPServer...,
    synchronizationInterval: Duration = .seconds(64),
    backupFilePath: String? = nil
) -> SNTPClient {
    SynchronizedSNTPClient(
        ntpServers: servers,
        synchronizationInterval: synchronizationInterval,
        backupFilePath: backupFilePath
    )
}

@available(iOS 16, tvOS 16, macOS 13, *)
public func SynchronizedSNTPClient(
    ntpServers: [NTPServer],
    synchronizationInterval: Duration = .seconds(64),
    backupFilePath: String? = nil
) -> SNTPClient {
    let client = SNTPClient(
        ntpServers: ntpServers,
        synchronizationInterval: synchronizationInterval,
        backupFilePath: backupFilePath
    )
    client.enableSynchronization()
    return client
}
