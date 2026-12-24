import CommerceKit
import SwiftUI

struct WishlistView: View {
    @ObservedObject var model: StoreModel<WishlistState>
    let onProduct: (String) -> Void
    let onBrowse: () -> Void

    var body: some View {
        Group {
            if model.state.phase is ScreenPhaseEmpty {
                MessageView(
                    icon: "heart",
                    title: "Nothing saved yet",
                    message: "Tap the heart on a product to keep it here.",
                    actionTitle: "Browse products",
                    action: onBrowse
                )
            } else {
                ScrollView {
                    LazyVGrid(
                        columns: [GridItem(.adaptive(minimum: 156), spacing: Space.md, alignment: .top)],
                        spacing: Space.lg
                    ) {
                        ForEach(model.state.items, id: \.key) { item in
                            ProductCard(
                                model: ProductCardModel(title: item.title, imageKey: item.imageKey, price: item.price),
                                isSaved: true,
                                onOpen: { model.send(WishlistIntentOpen(id: item.id)) },
                                onToggleSaved: { model.send(WishlistIntentToggle(snapshot: item)) }
                            )
                        }
                    }
                    .padding(Space.lg)
                }
            }
        }
        .background(.pageBackground)
        .navigationTitle("Wishlist")
        .onReceive(model.effects) { effect in
            if let open = effect as? WishlistEffectOpenProduct { onProduct(idText(open.id)) }
        }
    }
}

private extension WishlistSnapshot {
    var key: String { idText(id) }
}
