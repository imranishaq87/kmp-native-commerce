import CommerceKit
import SwiftUI

struct CheckoutView: View {
    let onPlaced: (String) -> Void
    @StateObject private var model = StoreModel<CheckoutState>(CommerceBootstrap.shared.checkoutStore())

    var body: some View {
        Group {
            if model.state.phase is ScreenPhaseEmpty {
                MessageView(icon: "bag", title: "Nothing to check out", message: "Add something to your cart first.")
            } else {
                form
            }
        }
        .background(.pageBackground)
        .navigationTitle("Checkout")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar(.hidden, for: .tabBar)
        .onAppear { model.send(CheckoutIntentAppear.shared) }
        .onReceive(model.effects) { effect in
            if let order = effect as? CheckoutEffectOpenOrder { onPlaced(idText(order.id)) }
        }
    }

    private var form: some View {
        ScrollView {
            VStack(spacing: Space.lg) {
                address
                delivery
                VStack(alignment: .leading, spacing: Space.sm) {
                    SectionTitle(icon: "creditcard", title: "Payment")
                    Text("Demo card").commerceFont(.body).foregroundStyle(.textPrimary)
                    Text("Fixture payment. No card is charged.").commerceFont(.small).foregroundStyle(.textSecondary)
                }
                .card()
                OrderSummary(state: model.state)
            }
            .padding(Space.lg)
        }
        .scrollDismissesKeyboard(.interactively)
        .safeAreaInset(edge: .bottom, spacing: 0) { placeOrderBar }
    }

    private var address: some View {
        VStack(alignment: .leading, spacing: Space.md) {
            SectionTitle(icon: "mappin.and.ellipse", title: "Deliver to")
            field("Full name", .name, kind: .name)
            field("Street address", .street, kind: .street)
            HStack(alignment: .top, spacing: Space.md) {
                field("City", .city, kind: .city)
                field("Postal code", .postalcode, kind: .postalCode)
            }
        }
        .card()
    }

    private func field(_ title: LocalizedStringKey, _ field: DomainCheckoutField, kind: FieldKind) -> some View {
        let current = model.state.field(field: field)
        return CommerceTextField(title: title, value: current.value, kind: kind, errorCode: current.status.errorCode) {
            model.send(CheckoutIntentFieldChanged(field: field, value: $0))
        }
    }

    private var delivery: some View {
        VStack(alignment: .leading, spacing: Space.md) {
            SectionTitle(icon: "truck.box", title: "Delivery")
            ForEach(model.state.summary.shippingOptions, id: \.id) { option in
                ShippingRow(option: option, isSelected: option.id == model.state.shippingId) {
                    model.send(CheckoutIntentShippingSelected(id: option.id))
                }
            }
        }
        .card()
    }

    private var placeOrderBar: some View {
        BottomBar {
            if let failed = model.state.phase as? ScreenPhaseFailed {
                Text(errorText(failed.error)).commerceFont(.small).foregroundStyle(.danger)
            }
            if model.state.summary.hasStockProblem {
                Text("Some items are no longer available in this quantity. Go back to your cart to change them.")
                    .commerceFont(.small)
                    .foregroundStyle(.danger)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
            if let total = model.state.total {
                SummaryRow(title: "Total", value: formatMoney(total), font: .bodyStrong)
            }
            PrimaryButton(
                title: "Place order", isEnabled: model.state.canSubmit, isLoading: model.state.isPlacing
            ) { model.send(CheckoutIntentSubmit.shared) }
        }
    }
}

private struct ShippingRow: View {
    let option: ModelShippingOption
    let isSelected: Bool
    let onSelect: () -> Void

    var body: some View {
        Button(action: onSelect) {
            HStack(spacing: Space.md) {
                Image(systemName: isSelected ? "largecircle.fill.circle" : "circle")
                    .foregroundStyle(isSelected ? .accent : .textSecondary)
                VStack(alignment: .leading) {
                    Text(option.id == "express" ? "Express" : "Standard").commerceFont(.bodyStrong)
                    Text("\(Int(option.minDays))–\(Int(option.maxDays)) days")
                        .commerceFont(.small).foregroundStyle(.textSecondary)
                }
                Spacer()
                ShippingPrice(price: option.price).commerceFont(.bodyStrong)
            }
            .foregroundStyle(.textPrimary)
            .padding(Space.md)
            .overlay(
                RoundedRectangle(cornerRadius: Corner.medium)
                    .strokeBorder(isSelected ? .accent : .outline, lineWidth: isSelected ? 2 : 1)
            )
            .contentShape(Rectangle())
        }
        .buttonStyle(PressedStyle())
        .accessibilityAddTraits(isSelected ? .isSelected : [])
    }
}

private struct ShippingPrice: View {
    let price: Money

    var body: some View {
        price.minor == 0 ? Text("Free") : Text(verbatim: formatMoney(price))
    }
}

private struct OrderSummary: View {
    let state: CheckoutState

    var body: some View {
        VStack(alignment: .leading, spacing: Space.md) {
            SectionTitle(icon: "bag", title: "Your order")
            ForEach(Array(state.summary.lines.enumerated()), id: \.offset) { _, line in
                HStack(spacing: Space.md) {
                    ProductImage(imageKey: line.imageKey).frame(width: 48)
                    VStack(alignment: .leading, spacing: 0) {
                        Text(verbatim: "\(line.quantity) × \(line.title)").commerceFont(.smallStrong)
                        VariantLabel(label: line.variantLabel)
                        StockNote(problem: line.stockProblem)
                    }
                    Spacer()
                    Text(verbatim: formatMoney(line.lineTotal)).commerceFont(.smallStrong)
                }
            }
            Divider()
            if let subtotal = state.summary.subtotal {
                SummaryRow(title: "Subtotal", value: formatMoney(subtotal))
            }
            if let shipping = state.shipping {
                HStack {
                    Text("Delivery")
                    Spacer()
                    ShippingPrice(price: shipping.price)
                }
                .commerceFont(.body)
            }
        }
        .foregroundStyle(.textPrimary)
        .card()
    }
}
