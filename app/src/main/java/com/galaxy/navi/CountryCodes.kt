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
            "uk" to "GB", "canada" to "CA", "canadá" to "CA", "japon" to "JP", "japón" to "JP",
            "singapur" to "SG", "holanda" to "NL", "india" to "IN", "italia" to "IT"
        )
        return map[k] ?: if (k.length == 2) k.uppercase() else "all"
    }

    fun toName(code: String): String {
        val c = code.trim().uppercase()
        val names = mapOf(
            "US" to "EE.UU.", "PE" to "Perú", "MX" to "México", "BR" to "Brasil",
            "CO" to "Colombia", "AR" to "Argentina", "CL" to "Chile", "ES" to "España",
            "DE" to "Alemania", "FR" to "Francia", "GB" to "Reino Unido", "CA" to "Canadá",
            "JP" to "Japón", "SG" to "Singapur", "NL" to "Holanda", "IT" to "Italia",
            "RU" to "Rusia", "IN" to "India", "ID" to "Indonesia", "KR" to "Corea",
            "TR" to "Turquía", "VN" to "Vietnam", "TH" to "Tailandia", "PL" to "Polonia"
        )
        return names[c] ?: if (c.isNotEmpty()) c else "Desconocido"
    }
}
