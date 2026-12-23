import SwiftUI
import CommerceKit

struct CatalogView: View {
    var onProduct: (String) -> Void
    @State private var store = CommerceBootstrap.shared.catalogStore()
    @State private var state: CatalogState?
    @State private var watch: FlowWatch<AnyObject>?

    var body: some View {
        let current = state
        VStack(alignment: .leading) {
            TextField("Search", text: Binding(
                get: { current?.query ?? "" },
                set: { store.dispatch(intent: CatalogIntentQueryChanged(value: $0)) }
            ))
            .textFieldStyle(.roundedBorder)
            if current?.phase is ScreenPhaseLoading { ProgressView("Loading products…") }
            if current?.phase is ScreenPhaseEmpty { Text("No products match this search.") }
            if current?.phase is ScreenPhaseFailed {
                Text("Could not load the catalog.")
                Button("Retry") { store.dispatch(intent: CatalogIntentRetry.shared) }
            }
            let items = (current?.items as? [CatalogItem]) ?? []
            List(items, id: \.title) { item in
                Button {
                    onProduct(String(describing: item.id))
                } label: {
                    VStack(alignment: .leading) {
                        Text(item.title)
                        Text(formatMoney(item.price))
                    }
                }
            }
            if current?.hasMore == true {
                Button("Load more") { store.dispatch(intent: CatalogIntentLoadMore.shared) }
            }
        }
        .padding()
        .navigationTitle("Catalog")
        .onAppear {
            store.dispatch(intent: CatalogIntentAppear.shared)
            watch = FlowWatch(flow: store.state)
            watch?.start(onValue: { value in DispatchQueue.main.async { state = value as? CatalogState } })
        }
        .onDisappear { watch?.cancel() }
    }
}

struct ProductView: View {
    let id: String
    var onAdd: (Product) -> Void
    var onWish: (Product) -> Void
    @State private var store: ProductDetailsStore?
    @State private var state: ProductDetailsState?
    @State private var stateWatch: FlowWatch<AnyObject>?
    @State private var effectWatch: FlowWatch<AnyObject>?

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            if let product = state?.product {
                Text(product.title).font(.title)
                Text(formatMoney(product.price)).font(.headline)
                Text(product.description_)
                Button("Add to cart") { store?.dispatch(intent: ProductDetailsIntentAddToCart.shared) }
                Button("Toggle wishlist") { store?.dispatch(intent: ProductDetailsIntentToggleWishlist.shared) }
            } else if state?.phase is ScreenPhaseFailed {
                Text("Could not load this product.")
            } else {
                ProgressView("Loading product…")
            }
        }
        .padding()
        .onAppear {
            let created = CommerceBootstrap.shared.productStore(id: id)
            store = created
            created.dispatch(intent: ProductDetailsIntentAppear.shared)
            stateWatch = FlowWatch(flow: created.state)
            stateWatch?.start(onValue: { value in DispatchQueue.main.async { state = value as? ProductDetailsState } })
            effectWatch = FlowWatch(flow: created.effects)
            effectWatch?.start(onValue: { value in
                if let add = value as? ProductDetailsEffectAddToCart { onAdd(add.product) }
                if let wish = value as? ProductDetailsEffectToggleWishlist { onWish(wish.product) }
            })
        }
        .onDisappear {
            stateWatch?.cancel()
            effectWatch?.cancel()
            store?.close()
        }
    }
}

struct CartView: View {
    var onCheckout: () -> Void
    @State private var store = CommerceBootstrap.shared.cartStore()
    @State private var state: CartState?
    @State private var watch: FlowWatch<AnyObject>?
    @State private var effects: FlowWatch<AnyObject>?

    var body: some View {
        List {
            if state?.phase is ScreenPhaseEmpty { Text("Your cart is empty.") }
            ForEach((state?.lines as? [CartLineState]) ?? [], id: \.title) { line in
                HStack {
                    VStack(alignment: .leading) {
                        Text(line.title)
                        Text(formatMoney(line.lineTotal))
                    }
                    Spacer()
                    Button("-") { store.dispatch(intent: CartIntentQuantityChanged(id: line.id, quantity: line.quantity - 1)) }
                    Text("\(line.quantity)")
                    Button("+") { store.dispatch(intent: CartIntentQuantityChanged(id: line.id, quantity: line.quantity + 1)) }
                }
            }
            if let total = state?.total { Text("Total \(formatMoney(total))") }
            Button("Checkout") { store.dispatch(intent: CartIntentCheckout.shared) }
                .disabled(((state?.lines as? [CartLineState]) ?? []).isEmpty)
        }
        .navigationTitle("Cart")
        .onAppear {
            store.dispatch(intent: CartIntentAppear.shared)
            watch = FlowWatch(flow: store.state)
            watch?.start(onValue: { value in DispatchQueue.main.async { state = value as? CartState } })
            effects = FlowWatch(flow: store.effects)
            effects?.start(onValue: { value in
                if value is CartEffectOpenCheckout { onCheckout() }
            })
        }
        .onDisappear { watch?.cancel(); effects?.cancel() }
    }
}

struct WishlistView: View {
    var onProduct: (String) -> Void
    @State private var store = CommerceBootstrap.shared.wishlistStore()
    @State private var state: WishlistState?
    @State private var watch: FlowWatch<AnyObject>?

    var body: some View {
        let items = (state?.items as? [WishlistSnapshot]) ?? []
        List(items, id: \.title) { item in
            Button(item.title) { onProduct(String(describing: item.id)) }
        }
        .navigationTitle("Wishlist")
        .onAppear {
            store.dispatch(intent: WishlistIntentAppear.shared)
            watch = FlowWatch(flow: store.state)
            watch?.start(onValue: { value in DispatchQueue.main.async { state = value as? WishlistState } })
        }
        .onDisappear { watch?.cancel() }
    }
}

struct CheckoutView: View {
    var onPlaced: (String) -> Void
    @State private var store = CommerceBootstrap.shared.checkoutStore()
    @State private var state: CheckoutState?
    @State private var watch: FlowWatch<AnyObject>?
    @State private var effects: FlowWatch<AnyObject>?

    var body: some View {
        Form {
            Text("Mock payment method: \(state?.paymentMethodId ?? "mock-card")")
            TextField("Address", text: Binding(
                get: { state?.address ?? "" },
                set: { store.dispatch(intent: CheckoutIntentAddressChanged(value: $0)) }
            ))
            if state?.phase is ScreenPhaseFailed { Text("Order was not placed. You can try again.") }
            Button("Place order") { store.dispatch(intent: CheckoutIntentSubmit.shared) }
                .disabled(!(state?.canSubmit ?? false))
        }
        .navigationTitle("Checkout")
        .onAppear {
            store.dispatch(intent: CheckoutIntentAppear.shared)
            watch = FlowWatch(flow: store.state)
            watch?.start(onValue: { value in DispatchQueue.main.async { state = value as? CheckoutState } })
            effects = FlowWatch(flow: store.effects)
            effects?.start(onValue: { value in
                if let open = value as? CheckoutEffectOpenOrder { onPlaced(open.id as? String ?? "") }
            })
        }
        .onDisappear { watch?.cancel(); effects?.cancel(); store.close() }
    }
}

struct ProfileView: View {
    var onOrders: () -> Void
    @State private var store = CommerceBootstrap.shared.profileStore()
    @State private var state: ProfileState?
    @State private var watch: FlowWatch<AnyObject>?

    var body: some View {
        Form {
            Text(state?.email ?? "")
            TextField("Name", text: Binding(
                get: { state?.draftName ?? "" },
                set: { store.dispatch(intent: ProfileIntentNameChanged(value: $0)) }
            ))
            Button("Save") { store.dispatch(intent: ProfileIntentSave.shared) }
            Button("Orders", action: onOrders)
            Button("Log out") { store.dispatch(intent: ProfileIntentLogout.shared) }
        }
        .navigationTitle("Profile")
        .onAppear {
            store.dispatch(intent: ProfileIntentAppear.shared)
            watch = FlowWatch(flow: store.state)
            watch?.start(onValue: { value in DispatchQueue.main.async { state = value as? ProfileState } })
        }
        .onDisappear { watch?.cancel() }
    }
}

struct OrdersView: View {
    var onOrder: (String) -> Void
    @State private var store = CommerceBootstrap.shared.ordersStore()
    @State private var state: OrdersState?
    @State private var watch: FlowWatch<AnyObject>?

    var body: some View {
        List((state?.orders as? [ModelOrderSummary]) ?? [], id: \.placedAtEpochSeconds) { order in
            Button("\(order.id as? String ?? "") \(formatMoney(order.total))") { onOrder(order.id as? String ?? "") }
        }
        .navigationTitle("Orders")
        .onAppear {
            store.dispatch(intent: OrdersIntentAppear.shared)
            watch = FlowWatch(flow: store.state)
            watch?.start(onValue: { value in DispatchQueue.main.async { state = value as? OrdersState } })
        }
        .onDisappear { watch?.cancel(); store.close() }
    }
}

struct OrderDetailsView: View {
    let id: String
    @State private var store: OrderDetailsStore?
    @State private var state: OrderDetailsState?
    @State private var watch: FlowWatch<AnyObject>?

    var body: some View {
        VStack(alignment: .leading) {
            if let details = state?.details {
                Text(formatMoney(details.summary.total)).font(.headline)
                ForEach((details.lines as? [ModelOrderLine]) ?? [], id: \.title) { line in
                    Text("\(line.title) × \(line.quantity)")
                }
            }
        }
        .padding()
        .onAppear {
            let created = CommerceBootstrap.shared.orderStore(id: id)
            store = created
            created.dispatch(intent: OrderDetailsIntentAppear.shared)
            watch = FlowWatch(flow: created.state)
            watch?.start(onValue: { value in DispatchQueue.main.async { state = value as? OrderDetailsState } })
        }
        .onDisappear { watch?.cancel(); store?.close() }
    }
}
