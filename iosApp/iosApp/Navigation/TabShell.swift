import CommerceKit
import SwiftUI

struct TabShell: View {
    @StateObject private var router = ShopRouter()
    @StateObject private var cart = StoreModel<CartState>(CommerceBootstrap.shared.cartStore())
    @StateObject private var wishlist = StoreModel<WishlistState>(CommerceBootstrap.shared.wishlistStore())

    var body: some View {
        TabView(selection: $router.tab) {
            stack($router.home) {
                CatalogHomeView(
                    isSaved: { wishlist.state.contains(id: $0) },
                    onProduct: { router.home.append(.product($0)) },
                    onToggleSaved: { toggle($0.id, $0.title, $0.price, $0.imageKey) }
                )
            }
            .tabItem { Label("Home", systemImage: "house") }
            .tag(ShopTab.home)

            stack($router.wishlist) {
                WishlistView(
                    model: wishlist,
                    onProduct: { router.wishlist.append(.product($0)) },
                    onBrowse: { router.tab = .home }
                )
            }
            .tabItem { Label("Wishlist", systemImage: "heart") }
            .tag(ShopTab.wishlist)

            stack($router.cart) {
                CartView(
                    model: cart,
                    onCheckout: { router.cart.append(.checkout) },
                    onProduct: { router.cart.append(.product($0)) },
                    onBrowse: { router.tab = .home }
                )
            }
            .tabItem { Label("Cart", systemImage: "bag") }
            .badge(Int(cart.state.itemCount))
            .tag(ShopTab.cart)

            stack($router.profile) {
                ProfileView(
                    onOrders: { router.profile.append(.orders) },
                    onWishlist: { router.tab = .wishlist }
                )
            }
            .tabItem { Label("Profile", systemImage: "person") }
            .tag(ShopTab.profile)
        }
        .onDisappear { router.stopOpeningLinks() }
        .onAppear {
            router.startOpeningLinks()
            cart.send(CartIntentAppear.shared)
            wishlist.send(WishlistIntentAppear.shared)
        }
    }

    private func stack<Root: View>(_ path: Binding<[ShopRoute]>, @ViewBuilder root: () -> Root) -> some View {
        NavigationStack(path: path) {
            root().navigationDestination(for: ShopRoute.self) { destination($0) }
        }
    }

    @ViewBuilder private func destination(_ route: ShopRoute) -> some View {
        switch route {
        case .product(let id):
            ProductView(
                id: id,
                isSaved: { wishlist.state.contains(id: $0) },
                inCart: quantityInCart,
                onViewCart: router.showCart,
                onAddToCart: add,
                onToggleSaved: { toggle($0.id, $0.title, $0.price, $0.details.imageKey) }
            )
            .id(id)
        case .checkout:
            CheckoutView(onPlaced: router.showPlacedOrder)
        case .orders:
            OrdersView(onOrder: { router.profile.append(.order($0)) })
        case .order(let id):
            OrderDetailsView(id: id).id(id)
        }
    }

    private func quantityInCart(_ variantId: Any) -> Int {
        cart.state.lines.first { idText($0.variantId) == idText(variantId) }.map { Int($0.quantity) } ?? 0
    }

    private func add(_ product: Product, _ variant: ProductVariant) {
        cart.send(CartIntentAdd(snapshot: CartProductSnapshot(
            id: product.id,
            variantId: variant.id,
            title: product.title,
            variantLabel: variant.label,
            price: variant.price,
            imageKey: variant.imageKey
        )))
    }

    private func toggle(_ id: Any, _ title: String, _ price: Money, _ imageKey: String) {
        wishlist.send(WishlistIntentToggle(snapshot: WishlistSnapshot(
            id: id, title: title, price: price, imageKey: imageKey
        )))
    }
}
