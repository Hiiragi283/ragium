@file:Suppress("NOTHING_TO_INLINE")

package hiiragi283.lib.resource

import hiiragi283.lib.util.Identity
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.neoforged.neoforge.common.Tags

//    Identifier    //

/**
 * この[文字列][this]を[名前空間][Identifier.getNamespace]とした[ID][Identifier]を作成します。
 * @param path IDの[パス][Identifier.getPath]
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
inline fun String.toId(path: String): Identifier = Identifier.fromNamespaceAndPath(this, path)

/**
 * この[文字列][this]を[名前空間][Identifier.getNamespace]とした[ID][Identifier]を作成します。
 * @param path IDの[パス][Identifier.getPath]
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
fun String.toId(path: String, vararg path1: String): Identifier = this.toId(sequenceOf(path, *path1).joinToString(separator = "/"))

/**
 * 名前空間が`minecraft`となる[ID][Identifier]を作成します。
 * @param path IDの[パス][Identifier.getPath]
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
inline fun vanillaId(path: String): Identifier = Identifier.withDefaultNamespace(path)

/**
 * 名前空間が`minecraft`となる[ID][Identifier]を作成します。
 * @param path IDの[パス][Identifier.getPath]
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
fun vanillaId(path: String, vararg path1: String): Identifier = Identifier.DEFAULT_NAMESPACE.toId(path, *path1)

inline fun Identifier.modifyPath(operator: Identity<String>): Identifier {
    val oldPath: String = this.path
    val newPath: String = operator(oldPath)
    return if (newPath == oldPath) this else this.namespace.toId(newPath)
}

/**
 * この[Identifier]から，`block/`で前置された[ID][Identifier]を返します。
 * @author Hiiragi Tsubasa
 * @since 26.1.2
 */
val Identifier.blockId: Identifier get() = when {
    this.path.startsWith("block/") -> this
    else -> this.withPrefix("block/")
}

/**
 * この[Identifier]から，`item/`で前置された[ID][Identifier]を返します。
 * @author Hiiragi Tsubasa
 * @since 26.1.2
 */
val Identifier.itemId: Identifier get() = when {
    this.path.startsWith("item/") -> this
    else -> this.withPrefix("item/")
}

/**
 * @see Identifier.toDebugFileName
 * @author Hiiragi Tsubasa
 * @since 26.1.6
 */
val Identifier.debugPath: String get() = this.path.replace('/', '_')

//    ResourceKey    //

/**
 * この[ResourceKey]を翻訳キーに変換します。
 * @see Tags.getTagTranslationKey
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
inline fun ResourceKey<*>.toLanguageKey(): String = buildString {
    val registryId: Identifier = this@toLanguageKey.registry()
    val keyId: Identifier = this@toLanguageKey.identifier()

    append(registryId.toShortLanguageKey().replace('/', '.'))
    append('.')
    append(keyId.namespace)
    append('.')
    append(keyId.path.replace('/', '.'))
}

/**
 * この[ResourceKey]を翻訳キーに変換します。
 * @see Tags.getTagTranslationKey
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
inline fun ResourceKey<*>.toLanguageKey(suffix: String): String = buildString {
    val registryId: Identifier = this@toLanguageKey.registry()
    val keyId: Identifier = this@toLanguageKey.identifier()

    append(registryId.toShortLanguageKey().replace('/', '.'))
    append('.')
    append(keyId.namespace)
    append('.')
    append(keyId.path.replace('/', '.'))
    append('.')
    append(suffix)
}
