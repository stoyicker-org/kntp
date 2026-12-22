import Foundation
import KNTPMilliseconds
import XCTest

final class KNTPMillisecondsTests: XCTestCase {
    func testDefaultsAndUnavailableTime() {
        let server = NTPServer(hostName: "localhost")
        XCTAssertEqual(server.queryConnectTimeoutMs, 5_000)
        XCTAssertEqual(server.queryReadTimeoutMs, 5_000)
        XCTAssertEqual(server.protocolFamilies, [.inet])
        XCTAssertEqual(server.queriesPerResolvedAddress, 3)
        XCTAssertEqual(server.waitBetweenResolvedAddressQueriesMs, 2_000)
        XCTAssertEqual(server.ntpVersion, .four)
        XCTAssertEqual(server.maxRootDelayMs, .max)
        XCTAssertEqual(server.maxRootDispersionMs, .max)
        XCTAssertEqual(server.dnsResolutionTimeoutMs, 30_000)

        let client = SNTPClient(server)
        XCTAssertEqual(client.synchronizationIntervalMs, 64_000)
        XCTAssertNil(client.backupFilePath)
        let immediate: Int64? = client.epochTimeOrNullMs
        XCTAssertNil(immediate)
    }

    func testVariadicFactoryAndArrayInitializer() {
        let server = NTPServer(
            hostName: "localhost",
            queryReadTimeoutMs: 123,
            protocolFamilies: [.inet6, .inet],
            queriesPerResolvedAddress: 0,
            ntpVersion: .three
        )
        let client = SynchronizedSNTPClient(server, server, synchronizationIntervalMs: 12_345)
        defer { client.disableSynchronization() }
        XCTAssertEqual(client.ntpServers.count, 2)
        XCTAssertEqual(client.synchronizationIntervalMs, 12_345)
        let other = SNTPClient(ntpServers: client.ntpServers)
        XCTAssertEqual(other.ntpServers[0].queryReadTimeoutMs, 123)
        XCTAssertEqual(other.ntpServers[1].protocolFamilies, [.inet6, .inet])
    }

    func testFactoryDefaults() {
        let client: SNTPClient = SynchronizedSNTPClient()
        defer { client.disableSynchronization() }
        XCTAssertEqual(client.synchronizationIntervalMs, 64_000)
        XCTAssertNil(client.backupFilePath)
        XCTAssertNil(client.epochTimeOrNullMs)
    }

    func testRestoredTimeIsNativeInt64() async throws {
        let url = FileManager.default.temporaryDirectory.appendingPathComponent(UUID().uuidString)
        defer { try? FileManager.default.removeItem(at: url) }
        let backup = #"{"synchronizedEpochTime":"PT0S","synchronizedAtReferenceEpochTime":"PT0S"}"#
        try backup.write(to: url, atomically: true, encoding: .utf8)
        let client = SynchronizedSNTPClient(ntpServers: [], backupFilePath: url.path)
        defer { client.disableSynchronization() }
        let immediate: Int64 = try XCTUnwrap(client.epochTimeOrNullMs)
        let awaited: Int64 = try await client.epochTimeMs()
        XCTAssertGreaterThan(immediate, Int64(Int32.max))
        XCTAssertEqual(Double(awaited), Double(immediate), accuracy: 5_000)
    }
}
