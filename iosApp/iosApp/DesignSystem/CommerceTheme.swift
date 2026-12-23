import SwiftUI
import CommerceKit

func formatMoney(_ money: Money) -> String {
    let formatter = NumberFormatter()
    formatter.numberStyle = .currency
    formatter.currencyCode = money.currency
    let digits = formatter.maximumFractionDigits
    let major = Double(money.minor) / pow(10, Double(digits))
    return formatter.string(from: NSNumber(value: major)) ?? "\(money.currency) \(money.minor)"
}
