import Combine
import CommerceKit
import Foundation

/// Owns one shared store for a screen. Hold it with `@StateObject`, so the store lives exactly as
/// long as the screen's identity. A tab switch or a pushed screen does not close it.
final class StoreModel<State: AnyObject>: ObservableObject {
    @Published private(set) var state: State
    let effects = PassthroughSubject<Any, Never>()

    private let store: any Store
    private let stateWatch: FlowWatch<AnyObject>
    private let effectWatch: FlowWatch<AnyObject>

    init(_ store: any Store) {
        guard let initial = store.state.value as? State else {
            preconditionFailure("The store does not publish \(State.self)")
        }
        self.store = store
        state = initial
        stateWatch = FlowWatch(flow: store.state)
        effectWatch = FlowWatch(flow: store.effects)
        stateWatch.start { [weak self] value in
            if let next = value as? State { self?.state = next }
        }
        effectWatch.start { [weak self] value in
            self?.effects.send(value)
        }
    }

    func send(_ intent: Any) {
        store.dispatch(intent: intent)
    }

    deinit {
        stateWatch.cancel()
        effectWatch.cancel()
        store.close()
    }
}

/// Shared ids are Kotlin value classes, which arrive in Swift as `Any` holding a string.
func idText(_ id: Any) -> String {
    id as? String ?? ""
}

extension FieldStatus {
    var errorCode: String? { (self as? FieldStatusInvalid)?.code }
}
