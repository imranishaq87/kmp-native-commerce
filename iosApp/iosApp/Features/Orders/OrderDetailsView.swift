import CommerceKit
import SwiftUI

struct OrderDetailsView: View {
    @StateObject private var model: StoreModel<OrderDetailsState>

    init(id: String) {
        _model = StateObject(wrappedValue: StoreModel(CommerceBootstrap.shared.orderStore(id: id)))
    }

    var body: some View {
        ZStack {
            Color.pageBackground.ignoresSafeArea()
            if let details = model.state.details {
                content(details)
            } else if model.state.phase is ScreenPhaseEmpty {
                MessageView(
                    icon: "shippingbox",
                    title: "Order not found",
                    message: "We couldn't find that order on this device."
                )
            }
        }
        .navigationTitle("Order")
        .navigationBarTitleDisplayMode(.inline)
        .onAppear { model.send(OrderDetailsIntentAppear.shared) }
    }

    private func content(_ details: ModelOrderDetails) -> some View {
        ScrollView {
            VStack(alignment: .leading, spacing: Space.lg) {
                HStack(spacing: Space.md) {
                    Image(systemName: "checkmark").font(.system(size: 20, weight: .semibold)).accessibilityHidden(true)
                    VStack(alignment: .leading) {
                        Text("Order placed").commerceFont(.title)
                        Text(verbatim: formatDate(epochSeconds: details.summary.placedAtEpochSeconds))
                            .commerceFont(.small)
                    }
                }
                .foregroundStyle(.onAccentContainer)
                .padding(Space.lg)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(.accentContainer, in: RoundedRectangle(cornerRadius: Corner.large))
                lines(details).card()
                if !details.address.isEmpty {
                    VStack(alignment: .leading, spacing: Space.sm) {
                        Text("Delivering to").commerceFont(.bodyStrong)
                        Text(verbatim: details.address).commerceFont(.body).foregroundStyle(.textSecondary)
                    }
                    .card()
                }
                Text("Reference \(idText(details.summary.id))").commerceFont(.label).foregroundStyle(.textSecondary)
            }
            .foregroundStyle(.textPrimary)
            .padding(Space.lg)
        }
    }

    private func lines(_ details: ModelOrderDetails) -> some View {
        VStack(alignment: .leading, spacing: Space.md) {
            ForEach(details.lines, id: \.key) { line in
                HStack(spacing: Space.md) {
                    ProductImage(imageKey: line.imageKey).frame(width: 56)
                    VStack(alignment: .leading) {
                        Text(verbatim: line.title).commerceFont(.smallStrong)
                        VariantLabel(label: line.variantLabel)
                        Text("Qty \(Int(line.quantity))").commerceFont(.small).foregroundStyle(.textSecondary)
                    }
                    Spacer()
                    Text(verbatim: formatMoney(line.lineTotal)).commerceFont(.smallStrong)
                }
            }
            Divider()
            if details.shipping.minor > 0 {
                SummaryRow(title: "Delivery", value: formatMoney(details.shipping))
            }
            SummaryRow(title: "Total", value: formatMoney(details.summary.total), font: .bodyStrong)
        }
    }
}

private extension ModelOrderLine {
    var key: String { idText(variantId) }
}
