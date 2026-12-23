import SwiftUI
import CommerceKit

struct TabShell: View {
    @State private var tab = 0
    @State private var homePath: [String] = []
    @State private var cartPath: [String] = []
    @State private var profilePath: [String] = []
    @State private var cartStore = CommerceBootstrap.shared.cartStore()
    @State private var wishlistStore = CommerceBootstrap.shared.wishlistStore()

    var body: some View {
        TabView(selection: $tab) {
            NavigationStack(path: $homePath) {
                CatalogView(onProduct: { homePath.append($0) })
                    .navigationDestination(for: String.self) { id in
                        ProductView(
                            id: id,
                            onAdd: { product in
                                cartStore.dispatch(intent: CartIntentAdd(snapshot: CartProductSnapshot(id: product.id, title: product.title, price: product.price)))
                            },
                            onWish: { product in
                                wishlistStore.dispatch(intent: WishlistIntentToggle(snapshot: WishlistSnapshot(id: product.id, title: product.title, price: product.price)))
                            }
                        )
                    }
            }
            .tabItem { Text("Home") }
            .tag(0)

            NavigationStack {
                WishlistView(onProduct: { id in
                    tab = 0
                    homePath.append(id)
                })
            }
            .tabItem { Text("Wishlist") }
            .tag(1)

            NavigationStack(path: $cartPath) {
                CartView(onCheckout: { cartPath.append("checkout") })
                    .navigationDestination(for: String.self) { value in
                        if value == "checkout" {
                            CheckoutView(onPlaced: { orderId in
                                tab = 3
                                profilePath.append(orderId)
                            })
                        }
                    }
            }
            .tabItem { Text("Cart") }
            .tag(2)

            NavigationStack(path: $profilePath) {
                ProfileView(onOrders: { profilePath.append("orders") })
                    .navigationDestination(for: String.self) { value in
                        if value == "orders" {
                            OrdersView(onOrder: { profilePath.append($0) })
                        } else {
                            OrderDetailsView(id: value)
                        }
                    }
            }
            .tabItem { Text("Profile") }
            .tag(3)
        }
        .onAppear {
            if let pending = CommerceBootstrap.shared.consumePending() as? AppRouteProduct {
                tab = 0
                homePath.append(pending.id as? String ?? "")
            }
        }
        .onDisappear {
            cartStore.close()
            wishlistStore.close()
        }
    }
}
