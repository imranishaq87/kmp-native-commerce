import CommerceKit
import SwiftUI

extension ColorToken {
    var color: Color {
        let light = lightArgb
        let dark = darkArgb
        return Color(UIColor { $0.userInterfaceStyle == .dark ? UIColor(argb: dark) : UIColor(argb: light) })
    }
}

private extension UIColor {
    convenience init(argb: Int64) {
        func channel(_ shift: Int64) -> CGFloat { CGFloat((argb >> shift) & 0xFF) / 255 }
        self.init(red: channel(16), green: channel(8), blue: channel(0), alpha: channel(24))
    }
}

extension ShapeStyle where Self == Color {
    static var accent: Color { ColorRoles.shared.accent.color }
    static var onAccent: Color { ColorRoles.shared.onAccent.color }
    static var accentContainer: Color { ColorRoles.shared.accentContainer.color }
    static var onAccentContainer: Color { ColorRoles.shared.onAccentContainer.color }
    static var pageBackground: Color { ColorRoles.shared.background.color }
    static var surface: Color { ColorRoles.shared.surface.color }
    static var surfaceVariant: Color { ColorRoles.shared.surfaceVariant.color }
    static var textPrimary: Color { ColorRoles.shared.textPrimary.color }
    static var textSecondary: Color { ColorRoles.shared.textSecondary.color }
    static var outline: Color { ColorRoles.shared.border.color }
    static var danger: Color { ColorRoles.shared.danger.color }
    static var onDanger: Color { ColorRoles.shared.onDanger.color }
    static var warning: Color { ColorRoles.shared.warning.color }
}

enum Space {
    static let xs = CGFloat(Spacing.shared.xs)
    static let sm = CGFloat(Spacing.shared.sm)
    static let md = CGFloat(Spacing.shared.md)
    static let lg = CGFloat(Spacing.shared.lg)
    static let xl = CGFloat(Spacing.shared.xl)
    static let xxl = CGFloat(Spacing.shared.xxl)
}

enum Corner {
    static let small = CGFloat(Radii.shared.md)
    static let medium = CGFloat(Radii.shared.lg)
    static let large = CGFloat(Radii.shared.xl)
}

enum CommerceFont {
    case display, headline, title, body, bodyStrong, small, smallStrong, label

    fileprivate var role: TypeRoles.Role {
        switch self {
        case .display: return TypeRoles.shared.display
        case .headline: return TypeRoles.shared.headline
        case .title: return TypeRoles.shared.title
        case .body, .bodyStrong: return TypeRoles.shared.body
        case .small, .smallStrong: return TypeRoles.shared.bodySmall
        case .label: return TypeRoles.shared.label
        }
    }

    fileprivate var weight: Font.Weight {
        if self == .bodyStrong || self == .smallStrong { return .semibold }
        switch role.weight {
        case 700...: return .bold
        case 600...: return .semibold
        case 500...: return .medium
        default: return .regular
        }
    }
}

/// Token sizes that still follow the reader's Dynamic Type setting.
private struct CommerceFontModifier: ViewModifier {
    @ScaledMetric private var size: CGFloat
    private let weight: Font.Weight

    init(_ font: CommerceFont) {
        _size = ScaledMetric(wrappedValue: CGFloat(font.role.sizeSp))
        weight = font.weight
    }

    func body(content: Content) -> some View {
        content.font(.system(size: size, weight: weight))
    }
}

extension View {
    func commerceFont(_ font: CommerceFont) -> some View {
        modifier(CommerceFontModifier(font))
    }

    func card() -> some View {
        padding(Space.lg)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(.surface, in: RoundedRectangle(cornerRadius: Corner.large))
    }
}

func formatMoney(_ money: Money) -> String {
    let formatter = NumberFormatter()
    formatter.numberStyle = .currency
    formatter.currencyCode = money.currency
    let major = Decimal(money.minor) / pow(10, formatter.maximumFractionDigits)
    return formatter.string(from: major as NSDecimalNumber) ?? "\(money.currency) \(major)"
}

func formatDate(epochSeconds: Int64) -> String {
    Date(timeIntervalSince1970: TimeInterval(epochSeconds)).formatted(date: .abbreviated, time: .omitted)
}
