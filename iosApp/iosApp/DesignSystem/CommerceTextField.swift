import SwiftUI

enum FieldKind {
    case text, name, email, password, newPassword, street, city, postalCode

    fileprivate var isSecure: Bool { self == .password || self == .newPassword }

    fileprivate var contentType: UITextContentType? {
        switch self {
        case .text: return nil
        case .name: return .name
        case .email: return .username
        case .password: return .password
        case .newPassword: return .newPassword
        case .street: return .fullStreetAddress
        case .city: return .addressCity
        case .postalCode: return .postalCode
        }
    }

    fileprivate var capitalization: TextInputAutocapitalization {
        switch self {
        case .email, .password, .newPassword: return .never
        case .postalCode: return .characters
        default: return .words
        }
    }
}

/// The field owns the text being edited. The store applies intents on another thread, so its value
/// can be a few keystrokes old. Those late echoes are recognized and never replace newer text.
/// Errors show after the field loses focus.
struct CommerceTextField: View {
    let title: LocalizedStringKey
    let value: String
    var kind = FieldKind.text
    var errorCode: String?
    let onChange: (String) -> Void

    @State private var text = ""
    /// Edits the store has not returned yet, oldest first.
    @State private var unconfirmed: [String] = []
    @State private var isRevealed = false
    @FocusState private var isFocused: Bool

    var body: some View {
        VStack(alignment: .leading, spacing: Space.xs) {
            Text(title).commerceFont(.label).foregroundStyle(.textSecondary).accessibilityHidden(true)
            HStack {
                input
                    .focused($isFocused)
                    .commerceFont(.body)
                    .foregroundStyle(.textPrimary)
                    .textContentType(kind.contentType)
                    .textInputAutocapitalization(kind.capitalization)
                    .autocorrectionDisabled()
                    .keyboardType(kind == .email ? .emailAddress : .default)
                    .accessibilityLabel(title)
                if kind.isSecure { revealButton }
            }
            .padding(.horizontal, Space.lg)
            .frame(minHeight: 52)
            .background(.surface, in: RoundedRectangle(cornerRadius: Corner.medium))
            .overlay(RoundedRectangle(cornerRadius: Corner.medium).strokeBorder(border, lineWidth: isFocused ? 2 : 1))
            .contentShape(Rectangle())
            .onTapGesture { isFocused = true }
            if let visibleError {
                Text(fieldErrorText(visibleError)).commerceFont(.label).foregroundStyle(.danger)
            }
        }
        .onAppear { text = value }
        .onChange(of: value, perform: receive)
    }

    /// Sends each edit from the setter. `onChange(of: text)` can skip edits made within one frame.
    private var editedText: Binding<String> {
        Binding {
            text
        } set: { next in
            guard next != text else { return }
            text = next
            unconfirmed.append(next)
            onChange(next)
        }
    }

    private func receive(_ stored: String) {
        if let echo = unconfirmed.firstIndex(of: stored) {
            unconfirmed.removeSubrange(...echo)
        } else if !isFocused {
            unconfirmed = []
            text = stored
        }
    }

    @ViewBuilder private var input: some View {
        if kind.isSecure && !isRevealed {
            SecureField("", text: editedText)
        } else {
            TextField("", text: editedText)
        }
    }

    private var revealButton: some View {
        Button { isRevealed.toggle() } label: {
            Image(systemName: isRevealed ? "eye.slash" : "eye")
                .foregroundStyle(.textSecondary)
                .frame(width: 48, height: 48)
        }
        .buttonStyle(PressedStyle())
        .padding(.trailing, -Space.md)
        .accessibilityLabel(isRevealed ? "Hide password" : "Show password")
    }

    private var visibleError: String? { isFocused ? nil : errorCode }

    private var border: Color {
        if visibleError != nil { return .danger }
        return isFocused ? .accent : .outline
    }
}
