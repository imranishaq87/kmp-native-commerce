import CommerceKit
import SwiftUI

/// The shell shows login when the session ends, so logout needs no callback.
struct ProfileView: View {
    let onOrders: () -> Void
    let onWishlist: () -> Void

    @StateObject private var model = StoreModel<ProfileState>(CommerceBootstrap.shared.profileStore())
    @State private var confirmsLogout = false

    var body: some View {
        let state = model.state
        ScrollView {
            VStack(alignment: .leading, spacing: Space.lg) {
                identity(state)
                VStack(spacing: 0) {
                    MenuRow(icon: "shippingbox", title: "Orders") { model.send(ProfileIntentOpenOrders.shared) }
                    Divider()
                    MenuRow(icon: "heart", title: "Wishlist", action: onWishlist)
                }
                .padding(.horizontal, Space.lg)
                .background(.surface, in: RoundedRectangle(cornerRadius: Corner.large))
                VStack(alignment: .leading, spacing: Space.md) {
                    Text("Your details").commerceFont(.title).foregroundStyle(.textPrimary)
                    CommerceTextField(title: "Full name", value: state.draftName, kind: .name) {
                        model.send(ProfileIntentNameChanged(value: $0))
                    }
                    PrimaryButton(title: "Save changes", isEnabled: state.canSave) {
                        model.send(ProfileIntentSave.shared)
                    }
                }
                .card()
                SecondaryButton(title: "Log out") { confirmsLogout = true }
            }
            .padding(Space.lg)
        }
        .scrollDismissesKeyboard(.interactively)
        .background(.pageBackground)
        .navigationTitle("Profile")
        .onAppear { model.send(ProfileIntentAppear.shared) }
        .onReceive(model.effects) { if $0 is ProfileEffectOpenOrders { onOrders() } }
        .alert("Log out?", isPresented: $confirmsLogout) {
            Button("Log out", role: .destructive) { model.send(ProfileIntentLogout.shared) }
            Button("Cancel", role: .cancel) {}
        } message: {
            Text("Your cart and wishlist stay on this device.")
        }
    }

    private func identity(_ state: ProfileState) -> some View {
        HStack(spacing: Space.lg) {
            Text(verbatim: state.name.prefix(1).uppercased())
                .commerceFont(.headline)
                .foregroundStyle(.onAccent)
                .frame(width: 64, height: 64)
                .background(.accent, in: Circle())
                .accessibilityHidden(true)
            VStack(alignment: .leading) {
                Text(verbatim: state.name).commerceFont(.title).foregroundStyle(.textPrimary)
                Text(verbatim: state.email).commerceFont(.small).foregroundStyle(.textSecondary)
            }
        }
    }
}

private struct MenuRow: View {
    let icon: String
    let title: LocalizedStringKey
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack(spacing: Space.md) {
                Image(systemName: icon).foregroundStyle(.accent).frame(width: 24)
                Text(title).commerceFont(.body).foregroundStyle(.textPrimary)
                Spacer()
                Image(systemName: "chevron.right").font(.system(size: 14, weight: .semibold))
                    .foregroundStyle(.textSecondary)
            }
            .frame(minHeight: 56)
            .contentShape(Rectangle())
        }
        .buttonStyle(PressedStyle())
    }
}
