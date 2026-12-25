import CommerceKit
import SwiftUI

/// Square crop of a product image. `imageKey` is an https address or the name of a bundled image.
/// A neutral placeholder shows until a photo has loaded, and stays when there is none.
struct ProductImage: View {
    let imageKey: String
    var cornerRadius = Corner.medium

    var body: some View {
        Color.clear
            .aspectRatio(1, contentMode: .fit)
            .overlay { artwork }
            .background(.surfaceVariant)
            .clipShape(RoundedRectangle(cornerRadius: cornerRadius))
            .accessibilityHidden(true)
    }

    @ViewBuilder private var artwork: some View {
        if let image = UIImage(named: "product_\(imageKey)") {
            Image(uiImage: image).resizable().scaledToFill()
        } else if imageKey.hasPrefix("https://"), let url = URL(string: imageKey) {
            RemoteImage(url: url)
        } else {
            ImagePlaceholder()
        }
    }
}

private struct ImagePlaceholder: View {
    var body: some View {
        Image(systemName: "bag").foregroundStyle(.textSecondary)
    }
}

/// Loads a photo while it is on screen. A photo that was already shown appears at once.
private struct RemoteImage: View {
    let url: URL
    @State private var loaded: (url: URL, image: UIImage)?

    private static let cache = NSCache<NSURL, UIImage>()

    var body: some View {
        Group {
            if let image = Self.cache.object(forKey: url as NSURL) ?? (loaded?.url == url ? loaded?.image : nil) {
                Image(uiImage: image).resizable().scaledToFill()
            } else {
                ImagePlaceholder()
            }
        }
        .task(id: url) { await load() }
    }

    /// Tries again after a lost connection. The task is cancelled when the photo leaves the screen.
    private func load() async {
        guard Self.cache.object(forKey: url as NSURL) == nil else { return }
        let request = URLRequest(url: url, cachePolicy: .returnCacheDataElseLoad)
        var pause: UInt64 = 1
        while !Task.isCancelled {
            do {
                let (data, _) = try await URLSession.shared.data(for: request)
                guard let image = await UIImage(data: data)?.byPreparingForDisplay() else { return }
                Self.cache.setObject(image, forKey: url as NSURL)
                loaded = (url, image)
                return
            } catch {
                try? await Task.sleep(nanoseconds: pause * 1_000_000_000)
                pause = min(pause * 2, 8)
            }
        }
    }
}

struct ProductCardModel {
    let title: String
    let imageKey: String
    let price: Money
    var compareAtPrice: Money?
    var discountPercent: Int?
    var rating: Double?
    var hasPriceRange = false
}

struct ProductCard: View {
    let model: ProductCardModel
    let isSaved: Bool
    let onOpen: () -> Void
    let onToggleSaved: () -> Void

    var body: some View {
        Button(action: onOpen) {
            VStack(alignment: .leading, spacing: Space.xs) {
                ProductImage(imageKey: model.imageKey)
                    .overlay(alignment: .topLeading) { DiscountBadge(percent: model.discountPercent) }
                Text(verbatim: model.title)
                    .commerceFont(.smallStrong)
                    .foregroundStyle(.textPrimary)
                    .lineLimit(1)
                    .padding(.top, Space.xs)
                HStack {
                    PriceView(
                        price: model.price, compareAt: model.compareAtPrice, font: .small, isFrom: model.hasPriceRange
                    )
                    Spacer(minLength: Space.xs)
                    if let rating = model.rating { RatingView(rating: rating) }
                }
            }
            .contentShape(Rectangle())
        }
        .buttonStyle(PressedStyle())
        .overlay(alignment: .topTrailing) { HeartButton(isSaved: isSaved, action: onToggleSaved) }
    }
}

struct PriceView: View {
    let price: Money
    var compareAt: Money?
    var font = CommerceFont.title
    /// Marks the lowest price of a product whose options cost different amounts.
    var isFrom = false

    var body: some View {
        // The earlier price moves to its own line when both do not fit.
        ViewThatFits(in: .horizontal) {
            HStack(spacing: Space.xs) { current; earlier }
            VStack(alignment: .leading, spacing: 0) { current; earlier }
        }
        .lineLimit(1)
        .minimumScaleFactor(0.8)
    }

    private var current: some View {
        (isFrom ? Text("From \(formatMoney(price))") : Text(verbatim: formatMoney(price)))
            .commerceFont(font)
            .foregroundStyle(compareAt == nil ? .textPrimary : .danger)
    }

    @ViewBuilder private var earlier: some View {
        if let compareAt {
            Text(verbatim: formatMoney(compareAt))
                .strikethrough()
                .commerceFont(.label)
                .foregroundStyle(.textSecondary)
                .accessibilityLabel("Was \(formatMoney(compareAt))")
        }
    }
}

/// The options a shopper chose. Shows nothing for a product without options.
struct VariantLabel: View {
    let label: String

    var body: some View {
        if !label.isEmpty {
            Text(verbatim: label).commerceFont(.small).foregroundStyle(.textSecondary)
        }
    }
}

/// Says why a line cannot be ordered as it is. Shows nothing without a problem.
struct StockNote: View {
    let problem: StockProblem?

    var body: some View {
        if let left = problem as? StockProblemOnlyLeft {
            Text("Only \(Int(left.available)) left").commerceFont(.smallStrong).foregroundStyle(.danger)
        } else if problem != nil {
            Text("Out of stock").commerceFont(.smallStrong).foregroundStyle(.danger)
        }
    }
}

struct RatingView: View {
    let rating: Double

    var body: some View {
        HStack(spacing: 2) {
            Image(systemName: "star.fill").font(.system(size: 11)).foregroundStyle(.warning)
            Text(verbatim: formatted).commerceFont(.label).foregroundStyle(.textPrimary)
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("Rated \(formatted) out of 5")
    }

    private var formatted: String { rating.formatted(.number.precision(.fractionLength(1))) }
}

struct DiscountBadge: View {
    let percent: Int?

    var body: some View {
        if let percent {
            Text(verbatim: "-\(percent)%")
                .commerceFont(.label)
                .foregroundStyle(.onDanger)
                .padding(.horizontal, Space.sm)
                .padding(.vertical, Space.xs)
                .background(.danger, in: RoundedRectangle(cornerRadius: Corner.small))
                .padding(Space.sm)
        }
    }
}
