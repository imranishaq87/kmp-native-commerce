import CommerceKit
import SwiftUI

/// A sold-out value stays selectable, so the shopper can still see it.
struct OptionPicker: View {
    let choices: OptionChoices
    let onSelect: (String) -> Void

    private let columns = [GridItem(.adaptive(minimum: 132), spacing: Space.sm)]

    var body: some View {
        VStack(alignment: .leading, spacing: Space.sm) {
            HStack(spacing: Space.xs) {
                Text("\(choices.name):").commerceFont(.bodyStrong).foregroundStyle(.textPrimary)
                Text(verbatim: choices.selected).commerceFont(.body).foregroundStyle(.textSecondary)
            }
            .accessibilityElement(children: .combine)
            LazyVGrid(columns: columns, alignment: .leading, spacing: Space.sm) {
                ForEach(choices.values, id: \.value) { option in
                    OptionButton(option: option) { onSelect(option.value) }
                }
            }
        }
    }
}

private struct OptionButton: View {
    let option: OptionValue
    let onSelect: () -> Void

    var body: some View {
        Button(action: onSelect) {
            HStack(spacing: Space.sm) {
                if let imageKey = option.imageKey {
                    ProductImage(imageKey: imageKey, cornerRadius: Corner.small).frame(width: 40)
                }
                Text(verbatim: option.value)
                    .strikethrough(!option.inStock)
                    .commerceFont(.smallStrong)
                    .foregroundStyle(option.inStock ? .textPrimary : .textSecondary)
            }
            .padding(.horizontal, Space.md)
            .padding(.vertical, Space.xs)
            .frame(maxWidth: .infinity, minHeight: 48)
            .background(.surface, in: RoundedRectangle(cornerRadius: Corner.medium))
            .overlay(
                RoundedRectangle(cornerRadius: Corner.medium)
                    .strokeBorder(option.selected ? .accent : .outline, lineWidth: option.selected ? 2 : 1)
            )
            .contentShape(Rectangle())
        }
        .buttonStyle(PressedStyle())
        .accessibilityLabel(option.inStock ? Text(verbatim: option.value) : Text("\(option.value), out of stock"))
        .accessibilityAddTraits(option.selected ? .isSelected : [])
    }
}
