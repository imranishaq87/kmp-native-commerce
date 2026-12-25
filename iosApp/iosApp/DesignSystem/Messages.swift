import CommerceKit
import SwiftUI

/// Centered icon, sentence, and optional next step, for empty and failed screens.
struct MessageView: View {
    let icon: String
    let title: LocalizedStringKey
    let message: LocalizedStringKey
    var actionTitle: LocalizedStringKey?
    var action: () -> Void = {}

    var body: some View {
        VStack(spacing: Space.sm) {
            Image(systemName: icon)
                .font(.system(size: 30))
                .foregroundStyle(.onAccentContainer)
                .frame(width: 80, height: 80)
                .background(.accentContainer, in: Circle())
                .accessibilityHidden(true)
            Text(title).commerceFont(.title).foregroundStyle(.textPrimary).padding(.top, Space.sm)
            Text(message).commerceFont(.body).foregroundStyle(.textSecondary)
            if let actionTitle {
                PrimaryButton(title: actionTitle, action: action).frame(maxWidth: 220).padding(.top, Space.md)
            }
        }
        .multilineTextAlignment(.center)
        .padding(Space.xxl)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }
}

struct ErrorView: View {
    let error: any AppError
    let onRetry: () -> Void

    var body: some View {
        MessageView(
            icon: "shippingbox",
            title: "Something went wrong",
            message: errorText(error),
            actionTitle: "Try again",
            action: onRetry
        )
    }
}

func errorText(_ error: any AppError) -> LocalizedStringKey {
    switch error {
    case is AppErrorOffline: return "You appear to be offline. Check your connection."
    case is AppErrorTimeout: return "This is taking too long. Try again in a moment."
    case is AppErrorUnauthorized: return "Your session has ended. Sign in again."
    case is AppErrorNotFound: return "We couldn't find that item."
    case is AppErrorValidation: return "Check the highlighted fields."
    default: return "We couldn't complete that. Try again."
    }
}

func fieldErrorText(_ code: String) -> LocalizedStringKey {
    switch code {
    case "email.invalid": return "Enter a valid email address"
    case "password.tooShort": return "Use at least 8 characters"
    case "name.tooShort": return "Enter at least 2 characters"
    case "street.tooShort": return "Enter your street and number"
    case "city.tooShort": return "Enter your city"
    case "postalCode.tooShort": return "Enter your postal code"
    default: return "Check this field"
    }
}

/// Pulsing block that holds the place of content while it loads.
struct Skeleton: View {
    @State private var isDim = false

    var body: some View {
        RoundedRectangle(cornerRadius: Corner.medium)
            .fill(.surfaceVariant)
            .opacity(isDim ? 0.45 : 1)
            .animation(.easeInOut(duration: 0.8).repeatForever(autoreverses: true), value: isDim)
            .onAppear { isDim = true }
            .accessibilityHidden(true)
    }
}
