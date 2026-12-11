package app.rork.xoa18lsfhdwhqm45gr0ar.data

import java.util.Locale

enum class AppLanguage(val code: String, val label: String) {
    ES("es", "ES"), EN("en", "EN"), PT("pt", "PT");

    val locale: Locale
        get() = when (this) {
            ES -> Locale.Builder().setLanguage("es").setRegion("ES").build()
            EN -> Locale.Builder().setLanguage("en").setRegion("US").build()
            PT -> Locale.Builder().setLanguage("pt").setRegion("BR").build()
        }

    val strings: Strings
        get() = when (this) {
            ES -> strings_es
            EN -> strings_en
            PT -> strings_pt
        }

    companion object {
        fun fromCode(code: String?): AppLanguage? = entries.firstOrNull { it.code == code }
    }
}

enum class StoryCategory(val icon: String, private val es: String, private val en: String, private val pt: String) {
    ORIGINS("🏡", "Orígenes y familia", "Origins and family", "Origens e família"),
    CHILDHOOD("👶", "Infancia y hogar", "Childhood and home", "Infância e lar"),
    SCHOOL("🏫", "Escuela y adolescencia", "School and adolescence", "Escola e adolescência"),
    LOVE("❤️", "Amor y relaciones", "Love and relationships", "Amor e relacionamentos"),
    CHILDREN("👨‍👧‍👦", "Hijos y familia propia", "Children and own family", "Filhos e família própria"),
    WORK("💼", "Trabajo y propósito", "Work and purpose", "Trabalho e propósito"),
    SPIRITUALITY("🌱", "Espiritualidad y creencias", "Spirituality and beliefs", "Espiritualidade e crenças"),
    LEGACY("🌟", "Reflexiones y legado", "Reflections and legacy", "Reflexões e legado");

    fun name(language: AppLanguage): String = when (language) {
        AppLanguage.ES -> es
        AppLanguage.EN -> en
        AppLanguage.PT -> pt
    }

    val questions: List<Question> get() = allQuestions.filter { it.category == this }
}

data class Question(
    val id: Int,
    val es: String,
    val en: String,
    val pt: String,
    val category: StoryCategory,
) {
    fun text(language: AppLanguage): String = when (language) {
        AppLanguage.ES -> es
        AppLanguage.EN -> en
        AppLanguage.PT -> pt
    }
}
