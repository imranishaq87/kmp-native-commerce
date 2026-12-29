import CommerceKit
import SwiftUI

struct CatalogHomeView: View {
    let isSaved: (Any) -> Bool
    let onProduct: (String) -> Void
    let onToggleSaved: (CatalogItem) -> Void

    @StateObject private var model = StoreModel<CatalogState>(CommerceBootstrap.shared.catalogStore())
    @State private var query = ""

    private let columns = [GridItem(.adaptive(minimum: 156), spacing: Space.md, alignment: .top)]

    var body: some View {
        let state = model.state
        ScrollView {
            LazyVStack(alignment: .leading, spacing: Space.lg) {
                if state.freshness is FreshnessCached {
                    Text("Showing saved products. Pull down to refresh.")
                        .commerceFont(.small).foregroundStyle(.textSecondary)
                }
                CategoryBar(categories: state.categories, selected: state.filter.categoryId) {
                    model.send(CatalogIntentCategorySelected(id: $0))
                }
                if let featured = state.featured {
                    FeaturedBanner(item: featured) { open(featured) }
                }
                if !state.deals.isEmpty { DealsRow(items: state.deals, onOpen: open) }
                products(state)
            }
            .padding(Space.lg)
        }
        .scrollDismissesKeyboard(.immediately)
        .background(.pageBackground)
        .navigationTitle("Find something good")
        .searchable(
            text: searchText, placement: .navigationBarDrawer(displayMode: .always), prompt: "Search products"
        )
        .autocorrectionDisabled()
        .refreshable { [weak model] in await model?.refresh() }
        .onAppear { model.send(CatalogIntentAppear.shared) }
        .onReceive(model.effects) { effect in
            if let open = effect as? CatalogEffectOpenProduct { onProduct(idText(open.id)) }
        }
    }

    /// Sends each edit from the setter. `onChange(of: query)` can skip edits made within one frame.
    private var searchText: Binding<String> {
        Binding {
            query
        } set: { next in
            guard next != query else { return }
            query = next
            model.send(CatalogIntentQueryChanged(value: next))
        }
    }

    @ViewBuilder private func products(_ state: CatalogState) -> some View {
        if state.phase is ScreenPhaseEmpty {
            MessageView(
                icon: "magnifyingglass", title: "No matches", message: "Try another word or a different category."
            )
        } else if let failed = state.phase as? ScreenPhaseFailed {
            ErrorView(error: failed.error) { model.send(CatalogIntentRetry.shared) }
        } else if state.phase is ScreenPhaseLoading || state.phase is ScreenPhaseIdle {
            LazyVGrid(columns: columns, spacing: Space.lg) {
                ForEach(0..<6, id: \.self) { _ in Skeleton().aspectRatio(0.8, contentMode: .fit) }
            }
        } else {
            Text(state.filter.isEmpty ? "All products" : "Results").commerceFont(.title).foregroundStyle(.textPrimary)
                .accessibilityAddTraits(.isHeader)
            LazyVGrid(columns: columns, spacing: Space.lg) {
                ForEach(state.items, id: \.key) { item in
                    ProductCard(
                        model: ProductCardModel(item),
                        isSaved: isSaved(item.id),
                        onOpen: { open(item) },
                        onToggleSaved: { onToggleSaved(item) }
                    )
                    .onAppear { if item.key == state.items.last?.key { model.send(CatalogIntentLoadMore.shared) } }
                }
            }
        }
    }

    private func open(_ item: CatalogItem) {
        model.send(CatalogIntentOpen(id: item.id))
    }
}

/// UIKit can keep the refresh control after its screen is gone. The refresh action therefore holds
/// the model weakly and does not capture the view, so the store still closes with the screen.
private extension StoreModel where State == CatalogState {
    /// Keeps the pull indicator until the store leaves the refreshing phase.
    @MainActor func refresh() async {
        send(CatalogIntentRefresh.shared)
        repeat {
            try? await Task.sleep(nanoseconds: 200_000_000)
        } while state.phase is ScreenPhaseRefreshing && !Task.isCancelled
    }
}

private extension CatalogItem {
    var key: String { idText(id) }
}

private extension ProductCardModel {
    init(_ item: CatalogItem) {
        self.init(
            title: item.title,
            imageKey: item.imageKey,
            price: item.price,
            compareAtPrice: item.compareAtPrice,
            discountPercent: item.discountPercent?.intValue,
            rating: item.rating?.doubleValue,
            hasPriceRange: item.hasPriceRange
        )
    }
}

private struct CategoryBar: View {
    let categories: [ProductCategory]
    let selected: String?
    let onSelect: (String?) -> Void

    var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: Space.sm) {
                chip(Text("All"), id: nil)
                ForEach(categories, id: \.id) { chip(Text(verbatim: $0.name), id: $0.id) }
            }
            .padding(.horizontal, Space.lg)
        }
        .padding(.horizontal, -Space.lg)
    }

    private func chip(_ title: Text, id: String?) -> some View {
        let isSelected = id == selected
        return Button { onSelect(id) } label: {
            title
                .commerceFont(.smallStrong)
                .foregroundStyle(isSelected ? .onAccent : .textPrimary)
                .padding(.horizontal, Space.lg)
                .frame(height: 38)
                .background(isSelected ? .accent : .surface, in: Capsule())
                .overlay(Capsule().strokeBorder(isSelected ? .clear : .outline))
                .frame(minHeight: 48)
                .contentShape(Rectangle())
        }
        .buttonStyle(PressedStyle())
        .accessibilityAddTraits(isSelected ? .isSelected : [])
    }
}

private struct FeaturedBanner: View {
    let item: CatalogItem
    let onOpen: () -> Void

    var body: some View {
        Button(action: onOpen) {
            HStack(spacing: 0) {
                VStack(alignment: .leading, spacing: Space.xs) {
                    Text("Featured").commerceFont(.label)
                    Text(verbatim: item.title).commerceFont(.headline)
                    PriceView(
                        price: item.price, compareAt: item.compareAtPrice, font: .bodyStrong, isFrom: item.hasPriceRange
                    )
                }
                .foregroundStyle(.onAccentContainer)
                .multilineTextAlignment(.leading)
                .padding(Space.lg)
                .frame(maxWidth: .infinity, alignment: .leading)
                ProductImage(imageKey: item.imageKey, cornerRadius: Corner.large)
                    .frame(maxWidth: .infinity)
            }
            .background(.accentContainer, in: RoundedRectangle(cornerRadius: Corner.large))
        }
        .buttonStyle(PressedStyle())
    }
}

private struct DealsRow: View {
    let items: [CatalogItem]
    let onOpen: (CatalogItem) -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: Space.md) {
            Text("On sale").commerceFont(.title).foregroundStyle(.textPrimary).accessibilityAddTraits(.isHeader)
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: Space.md) {
                    ForEach(items, id: \.key) { item in
                        Button { onOpen(item) } label: { deal(item) }.buttonStyle(PressedStyle())
                    }
                }
                .padding(.horizontal, Space.lg)
            }
            .padding(.horizontal, -Space.lg)
        }
    }

    private func deal(_ item: CatalogItem) -> some View {
        VStack(alignment: .leading, spacing: Space.xs) {
            ProductImage(imageKey: item.imageKey)
                .overlay(alignment: .topLeading) { DiscountBadge(percent: item.discountPercent?.intValue) }
            Text(verbatim: item.title).commerceFont(.small).foregroundStyle(.textPrimary).lineLimit(1)
            PriceView(
                price: item.price, compareAt: item.compareAtPrice, font: .smallStrong, isFrom: item.hasPriceRange
            )
        }
        .frame(width: 156)
    }
}
