import CommerceKit
import SwiftUI

/// The shell replaces this screen when the session becomes authenticated.
struct LoginView: View {
    let onSignup: () -> Void
    @StateObject private var model = StoreModel<LoginState>(CommerceBootstrap.shared.loginStore())

    var body: some View {
        let state = model.state
        AuthLayout(title: "Welcome back", subtitle: "Sign in to pick up where you left off.") {
            CommerceTextField(
                title: "Email", value: state.email, kind: .email, errorCode: state.emailStatus.errorCode
            ) { model.send(LoginIntentEmailChanged(value: $0)) }
            CommerceTextField(
                title: "Password", value: state.password, kind: .password, errorCode: state.passwordStatus.errorCode
            ) { model.send(LoginIntentPasswordChanged(value: $0)) }
            SubmitButton(title: "Sign in", phase: state.phase, isEnabled: state.canSubmit) {
                model.send(LoginIntentSubmit.shared)
            }
            SwitchPrompt(question: "New here?", action: "Create an account", onTap: onSignup)
        }
    }
}

struct SignupView: View {
    let onLogin: () -> Void
    @StateObject private var model = StoreModel<SignupState>(CommerceBootstrap.shared.signupStore())

    var body: some View {
        let state = model.state
        AuthLayout(title: "Create your account", subtitle: "Save favorites and keep track of your orders.") {
            CommerceTextField(
                title: "Full name", value: state.name, kind: .name, errorCode: state.nameStatus.errorCode
            ) { model.send(SignupIntentNameChanged(value: $0)) }
            CommerceTextField(
                title: "Email", value: state.email, kind: .email, errorCode: state.emailStatus.errorCode
            ) { model.send(SignupIntentEmailChanged(value: $0)) }
            CommerceTextField(
                title: "Password", value: state.password, kind: .newPassword, errorCode: state.passwordStatus.errorCode
            ) { model.send(SignupIntentPasswordChanged(value: $0)) }
            SubmitButton(title: "Create account", phase: state.phase, isEnabled: state.canSubmit) {
                model.send(SignupIntentSubmit.shared)
            }
            SwitchPrompt(question: "Already have an account?", action: "Sign in", onTap: onLogin)
        }
    }
}

private let fixtureNote: LocalizedStringKey = """
Demo fixture: any valid email and a password of 8 or more characters works. No real account is created.
"""

private struct AuthLayout<Form: View>: View {
    let title: LocalizedStringKey
    let subtitle: LocalizedStringKey
    @ViewBuilder let form: Form

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: Space.md) {
                HStack(alignment: .bottom, spacing: Space.md) {
                    ProductImage(imageKey: "lamp_brass").padding(.bottom, Space.xl)
                    ProductImage(imageKey: "chair_sage")
                    ProductImage(imageKey: "vase_terracotta").padding(.bottom, Space.xl)
                }
                .padding(.top, Space.xl)
                Text(title).commerceFont(.display).foregroundStyle(.textPrimary).accessibilityAddTraits(.isHeader)
                Text(subtitle).commerceFont(.body).foregroundStyle(.textSecondary)
                form
                Text(fixtureNote)
                    .commerceFont(.label)
                    .foregroundStyle(.textSecondary)
                    .multilineTextAlignment(.center)
                    .frame(maxWidth: .infinity)
            }
            .padding(Space.xl)
        }
        .scrollDismissesKeyboard(.interactively)
        .background(.pageBackground)
    }
}

private struct SubmitButton: View {
    let title: LocalizedStringKey
    let phase: any ScreenPhase
    let isEnabled: Bool
    let action: () -> Void

    var body: some View {
        if let failed = phase as? ScreenPhaseFailed {
            Text(errorText(failed.error)).commerceFont(.small).foregroundStyle(.danger)
        }
        PrimaryButton(title: title, isEnabled: isEnabled, isLoading: phase is ScreenPhaseLoading, action: action)
            .padding(.top, Space.sm)
    }
}

private struct SwitchPrompt: View {
    let question: LocalizedStringKey
    let action: LocalizedStringKey
    let onTap: () -> Void

    var body: some View {
        HStack(spacing: Space.xs) {
            Text(question).commerceFont(.small).foregroundStyle(.textSecondary)
            Button(action: onTap) {
                Text(action).commerceFont(.smallStrong).foregroundStyle(.accent).frame(minHeight: 48)
            }
            .buttonStyle(PressedStyle())
        }
        .frame(maxWidth: .infinity)
    }
}
