package com.saneenkp.fieldlog.model

data class VisitDraft(
    val shop: String = "",
    val outcome: Outcome? = null,
    val note: String = ""
) {
    val hasInput get() = shop.isNotBlank() || outcome != null || note.isNotBlank()
    val canSave get() = outcome != null && validText(shop, note)

    fun withShop(value: String) = if (value.length <= MAX_SHOP) copy(shop = value) else this
    fun withNote(value: String) = if (value.length <= MAX_NOTE) copy(note = value) else this

    companion object {
        const val MAX_SHOP = 100
        const val MAX_NOTE = 500

        fun validText(shop: String, note: String) =
            shop.isNotBlank() && shop.length <= MAX_SHOP && note.length <= MAX_NOTE
    }
}
