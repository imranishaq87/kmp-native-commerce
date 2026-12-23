import SwiftUI
import CommerceKit

struct LoginView: View {
    var onSignup: () -> Void
    @State private var store = CommerceBootstrap.shared.loginStore()
    @State private var state: LoginState?
    @State private var watchState: FlowWatch<AnyObject>?

    var body: some View {
        let current = state
        VStack(alignment: .leading, spacing: 12) {
            Text("Sign in").font(.title)
            Text("Mock fixture login. Any valid email and an 8+ character password succeed.")
                .font(.footnote)
            TextField("Email", text: Binding(
                get: { current?.email ?? "" },
                set: { store.dispatch(intent: LoginIntentEmailChanged(value: $0)) }
            ))
            SecureField("Password", text: Binding(
                get: { current?.password ?? "" },
                set: { store.dispatch(intent: LoginIntentPasswordChanged(value: $0)) }
            ))
            if current?.phase is ScreenPhaseFailed {
                Text("Sign-in failed. Try again.").foregroundStyle(.red)
            }
            Button(current?.phase is ScreenPhaseLoading ? "Signing in…" : "Sign in") {
                store.dispatch(intent: LoginIntentSubmit.shared)
            }
            .disabled(!(current?.canSubmit ?? false))
            Button("Create an account", action: onSignup)
        }
        .padding()
        .onAppear {
            watchState = FlowWatch(flow: store.state)
            watchState?.start(onValue: { value in
                DispatchQueue.main.async { state = value as? LoginState }
            })
        }
        .onDisappear { watchState?.cancel() }
    }
}

struct SignupView: View {
    var onLogin: () -> Void
    @State private var store = CommerceBootstrap.shared.signupStore()
    @State private var state: SignupState?
    @State private var watch: FlowWatch<AnyObject>?

    var body: some View {
        let current = state
        VStack(alignment: .leading, spacing: 12) {
            Text("Create account").font(.title)
            TextField("Name", text: Binding(get: { current?.name ?? "" }, set: { store.dispatch(intent: SignupIntentNameChanged(value: $0)) }))
            TextField("Email", text: Binding(get: { current?.email ?? "" }, set: { store.dispatch(intent: SignupIntentEmailChanged(value: $0)) }))
            SecureField("Password", text: Binding(get: { current?.password ?? "" }, set: { store.dispatch(intent: SignupIntentPasswordChanged(value: $0)) }))
            Button("Sign up") { store.dispatch(intent: SignupIntentSubmit.shared) }
                .disabled(!(current?.canSubmit ?? false))
            Button("Already have an account", action: onLogin)
        }
        .padding()
        .onAppear {
            watch = FlowWatch(flow: store.state)
            watch?.start(onValue: { value in DispatchQueue.main.async { state = value as? SignupState } })
        }
        .onDisappear {
            watch?.cancel()
            store.close()
        }
    }
}
