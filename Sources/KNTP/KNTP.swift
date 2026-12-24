import Foundation
import KNTPCore

/// The address families allowed during DNS resolution.
public enum ProtocolFamily: Sendable {
    case inet, inet6

    fileprivate var core: KNTPCore.ProtocolFamily {
        switch self {
        case .inet: return .inet
        case .inet6: return .inet6
        }
    }
}

public enum NTPVersion: Sendable {
    case zero, one, two, three, four

    fileprivate var core: KNTPCore.NTPVersion {
        switch self {
        case .zero: return .zero
        case .one: return .one
        case .two: return .two
        case .three: return .three
        case .four: return .four
        }
    }
}

private extension Duration {
    // Kotlin represents an unlimited root delay or dispersion with Int64.max.
    var normalizedLimit: Duration? {
        let milliseconds = wholeMilliseconds
        return milliseconds == .max ? nil : .milliseconds(milliseconds)
    }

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
public struct NTPServer: Sendable {
    public let hostName: String
    public let queryConnectTimeout: Duration
    public let queryReadTimeout: Duration
    public let protocolFamilies: [ProtocolFamily]
    public let queriesPerResolvedAddress: Int
    public let waitBetweenResolvedAddressQueries: Duration
    public let ntpVersion: NTPVersion
    public let maxRootDelay: Duration?
    public let maxRootDispersion: Duration?
    public let dnsResolutionTimeout: Duration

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
        precondition(Int32(exactly: queriesPerResolvedAddress) != nil, "Query count must fit Int32")
        self.hostName = hostName
        self.queryConnectTimeout = .milliseconds(queryConnectTimeout.wholeMilliseconds)
        self.queryReadTimeout = .milliseconds(queryReadTimeout.wholeMilliseconds)
        self.protocolFamilies = protocolFamilies
        self.queriesPerResolvedAddress = queriesPerResolvedAddress
        self.waitBetweenResolvedAddressQueries = .milliseconds(waitBetweenResolvedAddressQueries.wholeMilliseconds)
        self.ntpVersion = ntpVersion
        self.maxRootDelay = maxRootDelay?.normalizedLimit
        self.maxRootDispersion = maxRootDispersion?.normalizedLimit
        self.dnsResolutionTimeout = .milliseconds(dnsResolutionTimeout.wholeMilliseconds)
    }

    fileprivate var core: KNTPCore.NTPServer {
        KNTPCore.NTPServer(
            hostName: hostName,
            queryConnectTimeoutMs: queryConnectTimeout.wholeMilliseconds,
            queryReadTimeoutMs: queryReadTimeout.wholeMilliseconds,
            protocolFamilies: kotlinArray(protocolFamilies.map(\.core)),
            queriesPerResolvedAddress: Int32(queriesPerResolvedAddress),
            waitBetweenResolvedAddressQueriesMs: waitBetweenResolvedAddressQueries.wholeMilliseconds,
            ntpVersion: ntpVersion.core,
            maxRootDelayMs: maxRootDelay?.wholeMilliseconds ?? .max,
            maxRootDispersionMs: maxRootDispersion?.wholeMilliseconds ?? .max,
            dnsResolutionTimeoutMs: dnsResolutionTimeout.wholeMilliseconds
        )
    }
}

private func kotlinArray<T: AnyObject>(_ values: [T]) -> KotlinArray<T> {
    KotlinArray<T>(size: Int32(values.count)) { index in
        values[(index as NSNumber).intValue]
    }
}

/// A clock that starts with network synchronization disabled.
public final class SNTPClient {
    public let ntpServers: [NTPServer]
    public let synchronizationInterval: Duration
    public let backupFilePath: String?
    private let core: KNTPCore.SNTPClient

    public init(
        ntpServers: [NTPServer],
        synchronizationInterval: Duration = .seconds(64),
        backupFilePath: String? = nil
    ) {
        precondition(synchronizationInterval >= .milliseconds(1), "Minimum interval is 1 ms")
        self.ntpServers = ntpServers
        self.synchronizationInterval = .milliseconds(synchronizationInterval.wholeMilliseconds)
        self.backupFilePath = backupFilePath
        core = KNTPCore.SNTPClient(
            ntpServers: kotlinArray(ntpServers.map(\.core)),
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

    deinit { _ = core.disableSynchronization() }

    /// Time since the Unix epoch, or nil until a clock estimate is available.
    public var epochTimeOrNull: Duration? {
        core.epochTimeOrNullMs.map { .milliseconds($0.int64Value) }
    }

    /// Waits for the first estimate if necessary and returns time since the Unix epoch.
    public func epochTime() async throws -> Duration {
        let value = try await core.epochTimeMs()
        return .milliseconds((value as NSNumber).int64Value)
    }

    public func enableSynchronization() { _ = core.enableSynchronization() }
    public func disableSynchronization() { _ = core.disableSynchronization() }
}

/// Starts polling immediately. The first estimate may still be pending on return.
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
