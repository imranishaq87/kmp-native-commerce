import CommerceKit
import SwiftUI

@main
struct iOSApp: App {
    init() {
        CommerceBootstrap.shared.start(config: BootstrapConfig())
    }

    var body: some Scene {
        WindowGroup {
            RootView()
                .tint(.accent)
                .onOpenURL { CommerceBootstrap.shared.openLink(link: $0.absoluteString) }
        }
    }
}
