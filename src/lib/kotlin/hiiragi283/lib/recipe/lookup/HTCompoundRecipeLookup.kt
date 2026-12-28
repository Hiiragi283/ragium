package hiiragi283.lib.recipe.lookup

import hiiragi283.lib.recipe.HTRecipeHolder

/**
 * 複数の[HTRecipeLookup]を束ねた[HTRecipeLookup]の実装クラスです。
 * @param RECIPE レシピのクラス
 * @author Hiiragi Tsubasa
 * @since 26.1.19
 */
class HTCompoundRecipeLookup<out RECIPE : Any>(val children: Iterable<HTRecipeLookup<RECIPE>>) : HTRecipeLookup<RECIPE> {
    constructor(vararg children: HTRecipeLookup<RECIPE>) : this(children.toSet())

    override fun getAllRecipes(context: HTRecipeLookup.Context): Sequence<HTRecipeHolder<RECIPE>> =
        children.asSequence().flatMap { it.getAllRecipes(context) }
}
