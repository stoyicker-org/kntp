import Foundation
import KNTP
import XCTest

final class KNTPTests: XCTestCase {
    func testDefaults() throws {
        guard #available(iOS 16, tvOS 16, macOS 13, *) else { throw XCTSkip("Requires Duration") }
        let server = NTPServer(hostName: "localhost")
        XCTAssertEqual(server.queryConnectTimeout, .seconds(5))
        XCTAssertEqual(server.queryReadTimeout, .seconds(5))
        XCTAssertEqual(server.waitBetweenResolvedAddressQueries, .seconds(2))
        XCTAssertEqual(server.dnsResolutionTimeout, .seconds(30))
        XCTAssertNil(server.maxRootDelay)
        XCTAssertNil(server.maxRootDispersion)
        let client = SNTPClient(server)
        XCTAssertEqual(client.synchronizationInterval, .seconds(64))
        XCTAssertNil(client.backupFilePath)
        XCTAssertNil(client.epochTimeOrNull)
    }

    func testWholeMillisecondConversion() throws {
        guard #available(iOS 16, tvOS 16, macOS 13, *) else { throw XCTSkip("Requires Duration") }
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

    func testRestoredEpoch() async throws {
        guard #available(iOS 16, tvOS 16, macOS 13, *) else { throw XCTSkip("Requires Duration") }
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
