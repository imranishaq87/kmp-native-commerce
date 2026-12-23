import SwiftUI
import CommerceKit

struct RootView: View {
    @StateObject private var session = SessionObserver()
    @State private var showSignup = false
    @ObservedObject private var links = DeepLinkBox.shared

    var body: some View {
        Group {
            if session.state is SessionStateRestoring {
                ProgressView("Restoring session")
            } else if session.state is SessionStateAuthenticated {
                TabShell()
            } else if showSignup {
                SignupView(onLogin: { showSignup = false })
            } else {
                LoginView(onSignup: { showSignup = true })
            }
        }
        .onAppear { session.start() }
        .onChange(of: links.url) { value in
            guard let value else { return }
            let route = CommerceBootstrap.shared.parse(link: value)
            let decision = CommerceBootstrap.shared.guardRoute(route: route)
            if let redirect = decision as? GuardDecisionRedirectToLogin {
                CommerceBootstrap.shared.rememberPending(route: redirect.pending)
            } else if session.state is SessionStateAuthenticated {
                CommerceBootstrap.shared.rememberPending(route: route)
            }
        }
    }
}

final class SessionObserver: ObservableObject {
    @Published var state: any SessionState = SessionStateRestoring.shared
    private var watch: FlowWatch<AnyObject>?

    func start() {
        watch = FlowWatch(flow: CommerceBootstrap.shared.session())
        watch?.start(onValue: { [weak self] value in
            DispatchQueue.main.async { self?.state = value as! any SessionState }
        })
    }
}
