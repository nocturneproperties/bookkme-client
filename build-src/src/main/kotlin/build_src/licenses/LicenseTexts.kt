package build_src.licenses

object LicenseTexts {
    private val fingerprints = listOf(
        "Apache-2.0" to listOf("Apache License", "Version 2.0"),
        "MIT" to listOf("Permission is hereby granted, free of charge"),
        "BSD-3-Clause" to
            listOf("Redistribution and use in source and binary forms", "endorse or promote"),
        "BSD-2-Clause" to listOf("Redistribution and use in source and binary forms"),
        "ISC" to
            listOf(
                "Permission to use, copy, modify, and/or distribute this software for any purpose",
            ),
        "Zlib" to
            listOf("This software is provided 'as-is', without any express or implied warranty"),
    )
    private val copyrightLine = Regex("""^Copyright\b.*\S""")
    private val placeholder = Regex("""[\[<{](yyyy|year)[\]>}]""", RegexOption.IGNORE_CASE)
    private val spdxLicenseId = Regex("""[A-Za-z0-9.+-]+""")
    private val commentPrefix = Regex("""^[\s#*/]+""")

    fun spdxId(text: String): String? {
        val flat = text.replace(Regex("""\s+"""), " ")
        return fingerprints.firstOrNull { (_, markers) -> markers.all(flat::contains) }?.first
    }

    fun copyrightLines(text: String): List<String> {
        return text.lines()
            .map { it.replace(commentPrefix, "").trim() }
            .filter { copyrightLine.matches(it) && !placeholder.containsMatchIn(it) }
            .distinct()
    }

    fun spdxUrl(id: String): String? {
        if (!spdxLicenseId.matches(id) || id.startsWith(LICENSE_REF)) return null

        return "https://spdx.org/licenses/$id.html"
    }

    private const val LICENSE_REF = "LicenseRef-"
}
