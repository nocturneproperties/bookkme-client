package build_src.licenses

data class LicensedLibrary(
    val id: String,
    val name: String,
    val version: String?,
    val website: String?,
    val licenseIds: List<String>,
    val copyright: List<String>,
)

data class LicenseText(
    val id: String,
    val name: String,
    val url: String?,
)

data class LibraryReport(
    val libraries: List<LicensedLibrary>,
    val licenses: List<LicenseText>,
) {
    companion object {
        fun merge(reports: List<LibraryReport>): LibraryReport {
            return LibraryReport(
                libraries = reports.flatMap { it.libraries }.distinctBy { it.id },
                licenses = reports.flatMap { it.licenses }
                    .groupBy { it.id }
                    .map { (_, candidates) -> candidates.preferred() },
            )
        }

        private fun List<LicenseText>.preferred(): LicenseText {
            return sortedBy { it.url == null }.first()
        }
    }
}
