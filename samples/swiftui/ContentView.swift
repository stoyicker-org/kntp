import Foundation
import KNTP
import SwiftUI

struct ContentView: View {
    @Environment(\.scenePhase) private var phase
    @State private var client: SNTPClient?
    @State private var sync = true
    @State private var online = true

    private var polling: Bool { sync && online && phase == .active }

    var body: some View {
        GeometryReader { frame in
            ScrollView {
                VStack(spacing: 24) {
                    TimelineView(.periodic(from: .now, by: 0.1)) { _ in
                        readings(network: client?.epochTimeOrNull, device: .now)
                    }
                    VStack(spacing: 12) {
                        Button {
                            sync.toggle()
                        } label: {
                            Text(sync ? "Stop synchronization" : "Start synchronization")
                                .frame(maxWidth: .infinity)
                        }
                        .buttonStyle(.borderedProminent)
                        .foregroundStyle(.black)

                        Button {
                            online.toggle()
                        } label: {
                            Text(online ? "Block sample internet access" : "Allow sample internet access")
                                .frame(maxWidth: .infinity)
                        }
                        .buttonStyle(.bordered)
                    }
                    .controlSize(.large)
                }
                .frame(maxWidth: 360)
                .padding(24)
                .frame(maxWidth: .infinity, minHeight: frame.size.height)
            }
        }
        .background(Color(red: 0.06, green: 0.10, blue: 0.13).ignoresSafeArea())
        .preferredColorScheme(.dark)
        .tint(.mint)
        .onAppear { updatePolling(polling) }
        .onChange(of: polling) { updatePolling($0) }
        .onDisappear { client?.disableSynchronization() }
    }

    private func updatePolling(_ enabled: Bool) {
        // Keep the client and its last estimate when pausing SNTP traffic.
        if !enabled {
            client?.disableSynchronization()
        } else if let client {
            client.enableSynchronization()
        } else {
            let server = NTPServer(hostName: "time.google.com", queriesPerResolvedAddress: 1)
            client = SynchronizedSNTPClient(server, synchronizationInterval: .seconds(64))
        }
    }

    private func readings(network: Duration?, device: Date) -> some View {
        let estimate = network.map { Date(timeIntervalSince1970: $0 / .seconds(1)) }
        return VStack(spacing: 12) {
            Text("kntp   /   NETWORK TIME   ·   UTC")
                .font(.subheadline.bold())
                .foregroundStyle(.mint)
            Text(estimate.map { Self.utc.string(from: $0) } ?? "--:--:--")
                .font(.system(size: 56, weight: .medium, design: .monospaced))
                .lineLimit(1)
                .minimumScaleFactor(0.5)
            Text(status(hasEstimate: estimate != nil)).foregroundStyle(.mint)
            Text("Device time   \(Self.utc.string(from: device)) UTC")
                .padding(.top, 16)
            if let estimate {
                let offset = Int((estimate.timeIntervalSince(device) * 1_000).rounded())
                Text("Network minus device   \(offset) ms")
                if !sync || !online {
                    Text("Using the last clock estimate").font(.footnote)
                }
            } else {
                Text("Offset unavailable")
            }
        }
        .monospacedDigit()
    }

    private func status(hasEstimate: Bool) -> String {
        if !online { return "Offline · network access paused" }
        if !sync { return "Synchronization paused" }
        return hasEstimate ? "Synchronizing with time.google.com" : "Waiting for time.google.com"
    }

    private static let utc: DateFormatter = {
        let formatter = DateFormatter()
        formatter.locale = Locale(identifier: "en_US_POSIX")
        formatter.timeZone = TimeZone(secondsFromGMT: 0)
        formatter.dateFormat = "HH:mm:ss"
        return formatter
    }()
}
