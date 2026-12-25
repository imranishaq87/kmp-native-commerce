import CommerceKit
import SwiftUI

/// `id` names a product or one of its variants.
/// `isSaved` and `inCart` come from the shell because the catalog does not know those features.
struct ProductView: View {
    let isSaved: (Any) -> Bool
    let inCart: (Any) -> Int
    let onViewCart: () -> Void
    let onAddToCart: (Product, ProductVariant) -> Void
    let onToggleSaved: (Product) -> Void

    @StateObject private var model: StoreModel<ProductDetailsState>

    init(
        id: String,
        isSaved: @escaping (Any) -> Bool,
        inCart: @escaping (Any) -> Int,
        onViewCart: @escaping () -> Void,
        onAddToCart: @escaping (Product, ProductVariant) -> Void,
        onToggleSaved: @escaping (Product) -> Void
    ) {
        self.isSaved = isSaved
        self.inCart = inCart
        self.onViewCart = onViewCart
        self.onAddToCart = onAddToCart
        self.onToggleSaved = onToggleSaved
        _model = StateObject(wrappedValue: StoreModel(CommerceBootstrap.shared.productStore(id: id)))
    }

    var body: some View {
        Group {
            if let product = model.state.product, let variant = model.state.variant {
                content(product, variant)
            } else if let failed = model.state.phase as? ScreenPhaseFailed {
                ErrorView(error: failed.error) { model.send(ProductDetailsIntentRetry.shared) }
            } else {
                VStack(spacing: Space.md) {
                    Skeleton().aspectRatio(1, contentMode: .fit)
                    Skeleton().frame(height: 28)
                    Spacer()
                }
                .padding(Space.lg)
            }
        }
        .background(.pageBackground)
        .navigationBarTitleDisplayMode(.inline)
        .toolbar(.hidden, for: .tabBar)
        .toolbar {
            if let product = model.state.product {
                let isSaved = isSaved(product.id)
                ToolbarItem(placement: .topBarTrailing) {
                    Button { model.send(ProductDetailsIntentToggleWishlist.shared) } label: {
                        Image(systemName: isSaved ? "heart.fill" : "heart")
                            .foregroundStyle(isSaved ? .danger : .textPrimary)
                    }
                    .accessibilityLabel(isSaved ? "Remove from wishlist" : "Save to wishlist")
                }
            }
        }
        .onAppear { model.send(ProductDetailsIntentAppear.shared) }
        .onReceive(model.effects) { effect in
            if let add = effect as? ProductDetailsEffectAddToCart { onAddToCart(add.product, add.variant) }
            if let toggle = effect as? ProductDetailsEffectToggleWishlist { onToggleSaved(toggle.product) }
        }
    }

    private func content(_ product: Product, _ variant: ProductVariant) -> some View {
        ScrollView {
            VStack(alignment: .leading, spacing: Space.md) {
                ProductImage(imageKey: variant.imageKey, cornerRadius: Corner.large)
                    .overlay(alignment: .topLeading) {
                        DiscountBadge(percent: model.state.discountPercent?.intValue)
                    }
                Text(verbatim: product.title).commerceFont(.headline).padding(.top, Space.sm)
                HStack {
                    PriceView(price: variant.price, compareAt: variant.compareAtPrice)
                    Spacer()
                    if product.details.reviewCount > 0 {
                        RatingView(rating: product.details.rating)
                        Text("\(Int(product.details.reviewCount)) reviews")
                            .commerceFont(.label).foregroundStyle(.textSecondary)
                    }
                }
                Text(verbatim: product.description_).commerceFont(.body).foregroundStyle(.textSecondary)
                ForEach(model.state.choices, id: \.name) { choices in
                    OptionPicker(choices: choices) {
                        model.send(ProductDetailsIntentOptionSelected(name: choices.name, value: $0))
                    }
                }
                if !product.details.highlights.isEmpty {
                    VStack(alignment: .leading, spacing: Space.md) {
                        Text("Details").commerceFont(.bodyStrong)
                        ForEach(product.details.highlights, id: \.self) {
                            InfoRow(icon: "checkmark", text: Text(verbatim: $0))
                        }
                    }
                    .card()
                }
                VStack(alignment: .leading, spacing: Space.md) {
                    InfoRow(icon: "truck.box", text: Text("Free standard delivery in 3–5 days"))
                    InfoRow(icon: "arrow.uturn.backward", text: Text("Free returns within 30 days"))
                }
                .card()
            }
            .foregroundStyle(.textPrimary)
            .padding(Space.lg)
        }
        .safeAreaInset(edge: .bottom, spacing: 0) { purchaseBar(inStock: variant.inStock, inCart: inCart(variant.id)) }
    }

    private func purchaseBar(inStock: Bool, inCart: Int) -> some View {
        BottomBar {
            if inCart > 0 {
                Text("\(inCart) in your cart")
                    .commerceFont(.smallStrong)
                    .foregroundStyle(.accent)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
            HStack(spacing: Space.md) {
                if inCart > 0 { SecondaryButton(title: "View cart", action: onViewCart) }
                PrimaryButton(title: inStock ? "Add to cart" : "Out of stock", isEnabled: inStock) {
                    model.send(ProductDetailsIntentAddToCart.shared)
                }
            }
        }
    }
}

private struct InfoRow: View {
    let icon: String
    let text: Text

    var body: some View {
        HStack(spacing: Space.md) {
            Image(systemName: icon).foregroundStyle(.accent).frame(width: 24).accessibilityHidden(true)
            text.commerceFont(.small)
        }
    }
}
