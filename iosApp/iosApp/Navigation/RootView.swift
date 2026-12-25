import CommerceKit
import SwiftUI

struct RootView: View {
    @StateObject private var session = SessionModel()
    @State private var showsSignup = false

    var body: some View {
        ZStack {
            Color.pageBackground.ignoresSafeArea()
            if session.state is SessionStateRestoring {
                ProgressView()
            } else if session.state is SessionStateAuthenticated {
                TabShell()
            } else if showsSignup {
                SignupView(onLogin: { showsSignup = false })
            } else {
                LoginView(onSignup: { showsSignup = true })
            }
        }
    }
}

final class SessionModel: ObservableObject {
    @Published private(set) var state: any SessionState = SessionStateRestoring.shared
    private let watch: FlowWatch<AnyObject>

    init() {
        watch = FlowWatch(flow: CommerceBootstrap.shared.session())
        watch.start { [weak self] value in
            if let next = value as? any SessionState { self?.state = next }
        }
    }

    deinit {
        watch.cancel()
    }
}
