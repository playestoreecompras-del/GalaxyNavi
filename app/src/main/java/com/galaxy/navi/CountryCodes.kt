package com.galaxy.navi

object CountryCodes {
    fun resolve(raw: String): String {
        val k = raw.trim().lowercase()
        if (k.isEmpty() || k == "todos" || k == "all" || k == "global") return "all"
        val map = mapOf(
            "peru" to "PE", "perú" to "PE", "estados unidos" to "US", "usa" to "US",
            "mexico" to "MX", "méxico" to "MX", "brasil" to "BR", "brazil" to "BR",
            "espana" to "ES", "españa" to "ES", "colombia" to "CO", "argentina" to "AR",
            "chile" to "CL", "alemania" to "DE", "francia" to "FR", "reino unido" to "GB",
            "uk" to "GB", "canada" to "CA", "japon" to "JP", "japón" to "JP", "singapur" to "SG"
        )
        return map[k] ?: if (k.length == 2) k.uppercase() else "all"
    }
}
