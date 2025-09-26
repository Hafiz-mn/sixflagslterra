package com.sixflags.kmp.core.extensions

class ListItemsModifier<T>(
    val predicate: (T) -> Boolean,
    val transform: (T) -> T,
)

inline fun <T> List<T>.updateWhere(
    predicate: (T) -> Boolean,
    transform: (T) -> T,
): List<T> = map { if (predicate(it)) transform(it) else it }

inline fun <T> List<T>.updateWhere(
    vararg updates: ListItemsModifier<T>,
): List<T> = map { value ->
    var updatedValue = value

    updates.filter { it.predicate(value) }.forEach {
        updatedValue = it.transform(updatedValue)
    }

    updatedValue
}

inline fun <T> List<T>.removeWhere(
    crossinline predicate: (T) -> Boolean,
): List<T> {
    val internalList = toMutableList()
    internalList.removeAll { predicate(it) }
    return internalList
}

inline fun <T> List<T>.insertWhen(
    crossinline predicate: () -> Boolean,
    index: Int = lastIndex + 1,
    item: T,
): List<T> {
    val internalList = toMutableList()
    if (predicate()) internalList.add(index, item)
    return internalList
}

inline fun <T, reified E : T> List<T>.updateElementsWithType(
    transform: (E) -> T,
): List<T> = map { if (it is E) transform(it) else it }

inline fun <reified R> List<*>.firstInstanceOf(): R {
    return filterIsInstance<R>().first()
}

inline fun <reified R> List<*>.firstInstanceOfOrNull(): R? {
    return filterIsInstance<R>().firstOrNull()
}
