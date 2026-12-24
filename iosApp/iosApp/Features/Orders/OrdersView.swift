import CommerceKit
import SwiftUI

struct OrdersView: View {
    let onOrder: (String) -> Void
    @StateObject private var model = StoreModel<OrdersState>(CommerceBootstrap.shared.ordersStore())

    var body: some View {
        Group {
            if model.state.phase is ScreenPhaseEmpty {
                MessageView(icon: "shippingbox", title: "No orders yet", message: "Your orders will show up here.")
            } else {
                ScrollView {
                    LazyVStack(spacing: Space.md) {
                        ForEach(model.state.orders, id: \.key) { order in
                            Button { model.send(OrdersIntentOpen(id: order.id)) } label: { OrderCard(order: order) }
                                .buttonStyle(PressedStyle())
                        }
                    }
                    .padding(Space.lg)
                }
            }
        }
        .background(.pageBackground)
        .navigationTitle("Orders")
        .onAppear { model.send(OrdersIntentAppear.shared) }
        .onReceive(model.effects) { effect in
            if let open = effect as? OrdersEffectOpenOrder { onOrder(idText(open.id)) }
        }
    }
}

private extension ModelOrderSummary {
    var key: String { idText(id) }
}

private struct OrderCard: View {
    let order: ModelOrderSummary

    var body: some View {
        VStack(alignment: .leading, spacing: Space.md) {
            HStack {
                VStack(alignment: .leading) {
                    Text(verbatim: formatDate(epochSeconds: order.placedAtEpochSeconds)).commerceFont(.bodyStrong)
                    Text("\(Int(order.itemCount)) items").commerceFont(.small).foregroundStyle(.textSecondary)
                }
                Spacer()
                Text(verbatim: formatMoney(order.total)).commerceFont(.title)
            }
            HStack(spacing: Space.sm) {
                ForEach(Array(order.imageKeys.prefix(4).enumerated()), id: \.offset) { _, key in
                    ProductImage(imageKey: key).frame(width: 56)
                }
            }
        }
        .foregroundStyle(.textPrimary)
        .card()
    }
}
