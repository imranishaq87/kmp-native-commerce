import SwiftUI
import CommerceKit

@main
struct iOSApp: App {
    init() {
        CommerceBootstrap.shared.start(config: BootstrapConfig())
    }

    var body: some Scene {
        WindowGroup {
            RootView()
                .onOpenURL { url in
                    DeepLinkBox.shared.url = url.absoluteString
                }
        }
    }
}

final class DeepLinkBox: ObservableObject {
    static let shared = DeepLinkBox()
    @Published var url: String?
}
