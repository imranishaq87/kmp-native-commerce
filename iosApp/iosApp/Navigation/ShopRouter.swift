import CommerceKit
import SwiftUI

enum ShopTab: Hashable {
    case home, wishlist, cart, profile
}

enum ShopRoute: Hashable {
    case product(String)
    case checkout
    case orders
    case order(String)
}

/// Holds the selected tab and one stack per tab, and opens routes from deep links.
final class ShopRouter: ObservableObject {
    @Published var tab = ShopTab.home
    @Published var home: [ShopRoute] = []
    @Published var wishlist: [ShopRoute] = []
    @Published var cart: [ShopRoute] = []
    @Published var profile: [ShopRoute] = []

    private let routes = FlowWatch<AnyObject>(flow: CommerceBootstrap.shared.pendingRoutes())

    deinit {
        routes.cancel()
    }

    /// Listens for links while the tab shell is on screen. SwiftUI can keep this object for a while
    /// after logout, and a router that still listened would take the link meant for the next login.
    func startOpeningLinks() {
        routes.start { [weak self] value in
            guard let self, let route = value as? any AppRoute else { return }
            _ = CommerceBootstrap.shared.consumePending()
            self.open(route)
        }
    }

    func stopOpeningLinks() {
        routes.cancel()
    }

    func showCart() {
        cart = []
        tab = .cart
    }

    /// Checkout is finished, so it leaves the cart stack before the order opens.
    func showPlacedOrder(_ id: String) {
        cart = []
        showOrder(id)
    }

    private func showOrder(_ id: String) {
        profile = [.order(id)]
        tab = .profile
    }

    private func open(_ route: any AppRoute) {
        switch route {
        case let product as AppRouteProduct:
            home = [.product(idText(product.id))]
            tab = .home
        case let order as AppRouteOrderDetails: showOrder(idText(order.id))
        case is AppRouteCart: showCart()
        case is AppRouteWishlist: tab = .wishlist
        case is AppRouteProfile: tab = .profile
        case is AppRouteCatalogHome: tab = .home
        default: break
        }
    }
}
