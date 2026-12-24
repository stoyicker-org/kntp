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

/// A unicast NTP source. Timeouts and delay limits are expressed in milliseconds.
public struct NTPServer: Sendable {
    public let hostName: String
    public let queryConnectTimeoutMs: Int64
    public let queryReadTimeoutMs: Int64
    public let protocolFamilies: [ProtocolFamily]
    public let queriesPerResolvedAddress: Int
    public let waitBetweenResolvedAddressQueriesMs: Int64
    public let ntpVersion: NTPVersion
    public let maxRootDelayMs: Int64
    public let maxRootDispersionMs: Int64
    public let dnsResolutionTimeoutMs: Int64

    /// A limit of Int64.max corresponds to Kotlin's Duration.INFINITE.
    public init(
        hostName: String,
        queryConnectTimeoutMs: Int64 = 5_000,
        queryReadTimeoutMs: Int64 = 5_000,
        protocolFamilies: [ProtocolFamily] = [.inet],
        queriesPerResolvedAddress: Int = 3,
        waitBetweenResolvedAddressQueriesMs: Int64 = 2_000,
        ntpVersion: NTPVersion = .four,
        maxRootDelayMs: Int64 = .max,
        maxRootDispersionMs: Int64 = .max,
        dnsResolutionTimeoutMs: Int64 = 30_000
    ) {
        precondition(Int32(exactly: queriesPerResolvedAddress) != nil, "Query count must fit Int32")
        self.hostName = hostName
        self.queryConnectTimeoutMs = queryConnectTimeoutMs
        self.queryReadTimeoutMs = queryReadTimeoutMs
        self.protocolFamilies = protocolFamilies
        self.queriesPerResolvedAddress = queriesPerResolvedAddress
        self.waitBetweenResolvedAddressQueriesMs = waitBetweenResolvedAddressQueriesMs
        self.ntpVersion = ntpVersion
        self.maxRootDelayMs = maxRootDelayMs
        self.maxRootDispersionMs = maxRootDispersionMs
        self.dnsResolutionTimeoutMs = dnsResolutionTimeoutMs
    }

    fileprivate var core: KNTPCore.NTPServer {
        KNTPCore.NTPServer(
            hostName: hostName,
            queryConnectTimeoutMs: queryConnectTimeoutMs,
            queryReadTimeoutMs: queryReadTimeoutMs,
            protocolFamilies: kotlinArray(protocolFamilies.map(\.core)),
            queriesPerResolvedAddress: Int32(queriesPerResolvedAddress),
            waitBetweenResolvedAddressQueriesMs: waitBetweenResolvedAddressQueriesMs,
            ntpVersion: ntpVersion.core,
            maxRootDelayMs: maxRootDelayMs,
            maxRootDispersionMs: maxRootDispersionMs,
            dnsResolutionTimeoutMs: dnsResolutionTimeoutMs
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
    public let synchronizationIntervalMs: Int64
    public let backupFilePath: String?
    private let core: KNTPCore.SNTPClient

    public init(
        ntpServers: [NTPServer],
        synchronizationIntervalMs: Int64 = 64_000,
        backupFilePath: String? = nil
    ) {
        precondition(synchronizationIntervalMs > 0, "Synchronization interval must be positive")
        self.ntpServers = ntpServers
        self.synchronizationIntervalMs = synchronizationIntervalMs
        self.backupFilePath = backupFilePath
        core = KNTPCore.SNTPClient(
            ntpServers: kotlinArray(ntpServers.map(\.core)),
            synchronizationIntervalMs: synchronizationIntervalMs,
            backupFilePath: backupFilePath
        )
    }

    public convenience init(
        _ servers: NTPServer...,
        synchronizationIntervalMs: Int64 = 64_000,
        backupFilePath: String? = nil
    ) {
        self.init(
            ntpServers: servers,
            synchronizationIntervalMs: synchronizationIntervalMs,
            backupFilePath: backupFilePath
        )
    }

    deinit { _ = core.disableSynchronization() }

    /// Unix milliseconds, or nil until a backup or network estimate is available.
    public var epochTimeOrNullMs: Int64? { core.epochTimeOrNullMs?.int64Value }

    /// Waits for the first estimate if necessary and returns Unix milliseconds.
    @available(iOS 13, tvOS 13, macOS 11, *)
    public func epochTimeMs() async throws -> Int64 {
        let value = try await core.epochTimeMs()
        return (value as NSNumber).int64Value
    }

    public func enableSynchronization() { _ = core.enableSynchronization() }
    public func disableSynchronization() { _ = core.disableSynchronization() }
}

/// Starts polling immediately. The first estimate may still be pending on return.
public func SynchronizedSNTPClient(
    _ servers: NTPServer...,
    synchronizationIntervalMs: Int64 = 64_000,
    backupFilePath: String? = nil
) -> SNTPClient {
    SynchronizedSNTPClient(
        ntpServers: servers,
        synchronizationIntervalMs: synchronizationIntervalMs,
        backupFilePath: backupFilePath
    )
}

/// Starts polling with a dynamically constructed server list.
public func SynchronizedSNTPClient(
    ntpServers: [NTPServer],
    synchronizationIntervalMs: Int64 = 64_000,
    backupFilePath: String? = nil
) -> SNTPClient {
    let client = SNTPClient(
        ntpServers: ntpServers,
        synchronizationIntervalMs: synchronizationIntervalMs,
        backupFilePath: backupFilePath
    )
    client.enableSynchronization()
    return client
}
