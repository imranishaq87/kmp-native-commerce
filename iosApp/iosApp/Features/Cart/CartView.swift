import CommerceKit
import SwiftUI

struct CartView: View {
    @ObservedObject var model: StoreModel<CartState>
    let onCheckout: () -> Void
    let onProduct: (String) -> Void
    let onBrowse: () -> Void

    var body: some View {
        Group {
            if model.state.phase is ScreenPhaseEmpty {
                MessageView(
                    icon: "bag",
                    title: "Your cart is empty",
                    message: "Things you add will wait for you here.",
                    actionTitle: "Browse products",
                    action: onBrowse
                )
            } else {
                lines
            }
        }
        .background(.pageBackground)
        .navigationTitle("Cart")
        .onAppear { model.send(CartIntentAppear.shared) }
        .onReceive(model.effects) { if $0 is CartEffectOpenCheckout { onCheckout() } }
    }

    private var lines: some View {
        List(model.state.lines, id: \.key) { line in
            CartRow(line: line, onOpen: { onProduct(line.key) }) {
                model.send(CartIntentQuantityStepped(id: line.variantId, delta: $0))
            }
            .listRowBackground(Color.surface)
            .swipeActions {
                Button("Remove", role: .destructive) { model.send(CartIntentRemove(id: line.variantId)) }
            }
        }
        .listStyle(.insetGrouped)
        .scrollContentBackground(.hidden)
        .safeAreaInset(edge: .bottom, spacing: 0) {
            if let total = model.state.total, !model.state.lines.isEmpty {
                BottomBar {
                    SummaryRow(
                        title: "Subtotal (\(Int(model.state.itemCount)) items)",
                        value: formatMoney(total),
                        font: .bodyStrong
                    )
                    if model.state.hasStockProblem {
                        Text("Change or remove the marked items to check out.")
                            .commerceFont(.small)
                            .foregroundStyle(.danger)
                            .frame(maxWidth: .infinity, alignment: .leading)
                    }
                    PrimaryButton(
                        title: "Checkout", isEnabled: model.state.canCheckOut, isLoading: model.state.isCheckingStock
                    ) { model.send(CartIntentCheckout.shared) }
                }
            }
        }
    }
}

private struct CartRow: View {
    let line: CartLineState
    let onOpen: () -> Void
    let onStep: (Int32) -> Void

    var body: some View {
        HStack(spacing: Space.md) {
            Button(action: onOpen) { ProductImage(imageKey: line.imageKey).frame(width: 96) }
                .buttonStyle(PressedStyle())
                .accessibilityLabel(Text(verbatim: line.title))
            VStack(alignment: .leading, spacing: Space.sm) {
                VStack(alignment: .leading, spacing: 0) {
                    Text(verbatim: line.title).commerceFont(.bodyStrong).foregroundStyle(.textPrimary).lineLimit(2)
                    VariantLabel(label: line.variantLabel)
                    StockNote(problem: line.stockProblem)
                }
                Spacer(minLength: 0)
                HStack {
                    Text(verbatim: formatMoney(line.lineTotal)).commerceFont(.bodyStrong).foregroundStyle(.textPrimary)
                    Spacer()
                    QuantityStepper(quantity: Int(line.quantity), onStep: onStep)
                }
            }
        }
        .padding(.vertical, Space.xs)
    }
}

private extension CartLineState {
    var key: String { idText(variantId) }
}
