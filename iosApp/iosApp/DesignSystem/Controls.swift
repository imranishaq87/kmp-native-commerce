import SwiftUI

struct PrimaryButton: View {
    let title: LocalizedStringKey
    var isEnabled = true
    var isLoading = false
    let action: () -> Void

    var body: some View {
        Button {
            if !isLoading { action() }
        } label: {
            ZStack {
                Text(title).commerceFont(.bodyStrong).opacity(isLoading ? 0 : 1)
                if isLoading { ProgressView().tint(.onAccent) }
            }
            .frame(maxWidth: .infinity, minHeight: 52)
            .foregroundStyle(isActive ? .onAccent : .textSecondary)
            .background(isActive ? .accent : .surfaceVariant, in: RoundedRectangle(cornerRadius: Corner.medium))
        }
        .buttonStyle(PressedStyle())
        .disabled(!isActive)
    }

    private var isActive: Bool { isEnabled || isLoading }
}

struct SecondaryButton: View {
    let title: LocalizedStringKey
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(title)
                .commerceFont(.bodyStrong)
                .foregroundStyle(.textPrimary)
                .frame(maxWidth: .infinity, minHeight: 52)
                .overlay(RoundedRectangle(cornerRadius: Corner.medium).strokeBorder(.outline))
                .contentShape(Rectangle())
        }
        .buttonStyle(PressedStyle())
    }
}

/// Explicit style, so a list row never spreads one tap across all of its buttons.
struct PressedStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label.opacity(configuration.isPressed ? 0.7 : 1)
    }
}

struct HeartButton: View {
    let isSaved: Bool
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Image(systemName: isSaved ? "heart.fill" : "heart")
                .font(.system(size: 16, weight: .medium))
                .foregroundStyle(isSaved ? .danger : .textPrimary)
                .frame(width: 36, height: 36)
                .background(.surface, in: Circle())
                .frame(width: 48, height: 48)
                .contentShape(Rectangle())
        }
        .buttonStyle(PressedStyle())
        .accessibilityLabel(isSaved ? "Remove from wishlist" : "Save to wishlist")
    }
}

/// At a quantity of one the minus control becomes a remove control.
struct QuantityStepper: View {
    let quantity: Int
    let onStep: (Int32) -> Void

    var body: some View {
        HStack(spacing: 0) {
            step(
                quantity <= 1 ? "trash" : "minus",
                label: quantity <= 1 ? "Remove from cart" : "Decrease quantity",
                delta: -1
            )
            Text(verbatim: "\(quantity)").commerceFont(.bodyStrong).monospacedDigit().frame(minWidth: 24)
            step("plus", label: "Increase quantity", delta: 1)
        }
        .background(.surfaceVariant, in: RoundedRectangle(cornerRadius: Corner.medium))
    }

    private func step(_ icon: String, label: LocalizedStringKey, delta: Int32) -> some View {
        Button { onStep(delta) } label: {
            Image(systemName: icon)
                .font(.system(size: 15, weight: .medium))
                .foregroundStyle(.textPrimary)
                .frame(width: 48, height: 48)
                .contentShape(Rectangle())
        }
        .buttonStyle(PressedStyle())
        .accessibilityLabel(label)
    }
}

/// Holds a screen's main action above the bottom edge.
struct BottomBar<Content: View>: View {
    @ViewBuilder let content: Content

    var body: some View {
        VStack(spacing: Space.md) { content }
            .padding(Space.lg)
            .frame(maxWidth: .infinity)
            .background(.surface)
            .overlay(alignment: .top) { Divider() }
    }
}

struct SummaryRow: View {
    let title: LocalizedStringKey
    let value: String
    var font = CommerceFont.body

    var body: some View {
        HStack {
            Text(title)
            Spacer()
            Text(verbatim: value)
        }
        .commerceFont(font)
        .foregroundStyle(.textPrimary)
        .accessibilityElement(children: .combine)
    }
}

struct SectionTitle: View {
    let icon: String
    let title: LocalizedStringKey

    var body: some View {
        HStack(spacing: Space.sm) {
            Image(systemName: icon).foregroundStyle(.accent).accessibilityHidden(true)
            Text(title).commerceFont(.title).foregroundStyle(.textPrimary)
        }
        .accessibilityAddTraits(.isHeader)
    }
}
