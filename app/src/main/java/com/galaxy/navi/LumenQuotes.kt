package com.galaxy.navi

object LumenQuotes {
    private val quotes = listOf(
        "El futuro pertenece a quienes creen en la belleza de sus sueños.",
        "Cada día es una nueva oportunidad para iluminar tu camino.",
        "La curiosidad es la chispa que enciende el conocimiento.",
        "No busques los límites, explora las posibilidades.",
        "Grandes cosas nacen de pequeños comienzos.",
        "Tu potencial es infinito como el universo.",
        "Haz de hoy una obra de arte.",
        "La constancia transforma lo imposible en realidad.",
        "Confía en tu luz interior, siempre sabe hacia dónde ir.",
        "Atrévete a explorar más allá de lo conocido."
    )

    fun getRandom(): String = quotes.random()
}
