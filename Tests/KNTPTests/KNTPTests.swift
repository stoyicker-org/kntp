import Foundation
import KNTP
import XCTest

final class KNTPTests: XCTestCase {
    func testDefaults() {
        let server = NTPServer(hostName: "localhost")
        XCTAssertEqual(server.queryConnectTimeout, .seconds(5))
        XCTAssertEqual(server.queryReadTimeout, .seconds(5))
        XCTAssertEqual(server.waitBetweenResolvedAddressQueries, .seconds(2))
        XCTAssertEqual(server.dnsResolutionTimeout, .seconds(30))
        XCTAssertEqual(server.protocolFamilies, [.inet])
        XCTAssertEqual(server.queriesPerResolvedAddress, 3)
        XCTAssertEqual(server.ntpVersion, .four)
        XCTAssertNil(server.maxRootDelay)
        XCTAssertNil(server.maxRootDispersion)
        let client = SNTPClient(server)
        XCTAssertEqual(client.synchronizationInterval, .seconds(64))
        XCTAssertNil(client.backupFilePath)
        XCTAssertNil(client.epochTimeOrNull)
    }

    func testWholeMillisecondConversion() {
        let server = NTPServer(
            hostName: "localhost",
            queryReadTimeout: .microseconds(1_234_999),
            maxRootDelay: .milliseconds(456),
            maxRootDispersion: .seconds(Int64.max)
        )
        XCTAssertEqual(server.queryReadTimeout, .milliseconds(1_234))
        XCTAssertEqual(server.maxRootDelay, .milliseconds(456))
        XCTAssertNil(server.maxRootDispersion)
        let client = SNTPClient(ntpServers: [server], synchronizationInterval: .seconds(30))
        XCTAssertEqual(client.synchronizationInterval, .seconds(30))
    }

    func testVariadicFactoryAndArrayInitializer() {
        let server = NTPServer(
            hostName: "localhost",
            queryReadTimeout: .milliseconds(123),
            protocolFamilies: [.inet6, .inet],
            queriesPerResolvedAddress: 0,
            ntpVersion: .three
        )
        let client = SynchronizedSNTPClient(server, server, synchronizationInterval: .milliseconds(12_345))
        defer { client.disableSynchronization() }
        XCTAssertEqual(client.ntpServers.count, 2)
        XCTAssertEqual(client.synchronizationInterval, .milliseconds(12_345))
        let other = SNTPClient(ntpServers: client.ntpServers)
        XCTAssertEqual(other.ntpServers[0].queryReadTimeout, .milliseconds(123))
        XCTAssertEqual(other.ntpServers[1].protocolFamilies, [.inet6, .inet])
    }

    func testFactoryDefaults() {
        let client: SNTPClient = SynchronizedSNTPClient()
        defer { client.disableSynchronization() }
        XCTAssertEqual(client.synchronizationInterval, .milliseconds(64_000))
        XCTAssertNil(client.backupFilePath)
        XCTAssertNil(client.epochTimeOrNull)
    }

    func testRestoredEpoch() async throws {
        let url = FileManager.default.temporaryDirectory.appendingPathComponent(UUID().uuidString)
        defer { try? FileManager.default.removeItem(at: url) }
        let backup = #"{"synchronizedEpochTime":"PT0S","synchronizedAtReferenceEpochTime":"PT0S"}"#
        try backup.write(to: url, atomically: true, encoding: .utf8)
        let client = SynchronizedSNTPClient(backupFilePath: url.path)
        defer { client.disableSynchronization() }
        let immediate: Duration = try XCTUnwrap(client.epochTimeOrNull)
        let awaited: Duration = try await client.epochTime()
        XCTAssertGreaterThan(immediate, .seconds(1_000_000_000))
        XCTAssertLessThan(abs((awaited - immediate).components.seconds), 5)
    }
}
