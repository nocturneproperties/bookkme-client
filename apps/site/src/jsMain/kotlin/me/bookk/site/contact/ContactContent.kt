package me.bookk.site.contact

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.site.landing.Feature
import me.bookk.site.resources.SiteRes

class ContactChannel(
    val id: String,
    val title: StringDesc,
    val description: StringDesc,
    val action: StringDesc,
    val email: String,
    val topics: List<StringDesc>,
)

class CompanyDetail(
    val label: StringDesc,
    val lines: List<CompanyDetailLine>,
)

class CompanyDetailLine(
    val text: StringDesc,
    val link: String? = null,
)

object ContactContent {
    private const val SUPPORT_EMAIL = "support@bookkme.com"
    private const val LEGAL_EMAIL = "legal@bookkme.com"

    private const val SECURITY_EMAIL = "security@bookkme.com"
    private const val COMPANY_EMAIL = "contact@bookkme.com"
    private const val COMPANY_PHONE = "+380 73 059 70 41"
    private const val COMPANY_CODE = "46113892"

    val tips = listOf(
        Feature(
            SiteRes.strings.site_contact_appointment_question.desc(),
            SiteRes.strings.site_contact_appointment_answer.desc(),
        ),
        Feature(
            SiteRes.strings.site_contact_tip_deletion_title.desc(),
            SiteRes.strings.site_contact_tip_deletion_description.desc(),
        ),
        Feature(
            SiteRes.strings.site_contact_tip_sensitive_title.desc(),
            SiteRes.strings.site_contact_note_sensitive.desc(),
        ),
    )

    val channels = listOf(
        ContactChannel(
            "support",
            SiteRes.strings.site_contact_support_title.desc(),
            SiteRes.strings.site_contact_support_description.desc(),
            SiteRes.strings.site_contact_support_action.desc(),
            SUPPORT_EMAIL,
            listOf(
                SiteRes.strings.site_contact_support_topic_app.desc(),
                SiteRes.strings.site_contact_support_topic_access.desc(),
                SiteRes.strings.site_contact_support_topic_report.desc(),
                SiteRes.strings.site_contact_support_topic_complaints.desc(),
            ),
        ),
        ContactChannel(
            "legal",
            SiteRes.strings.site_contact_legal_title.desc(),
            SiteRes.strings.site_contact_legal_description.desc(),
            SiteRes.strings.site_contact_legal_action.desc(),
            LEGAL_EMAIL,
            listOf(
                SiteRes.strings.site_contact_legal_topic_policy.desc(),
                SiteRes.strings.site_contact_legal_topic_rights.desc(),
                SiteRes.strings.site_contact_legal_topic_businesses.desc(),
            ),
        ),
        ContactChannel(
            "security",
            SiteRes.strings.site_contact_security_title.desc(),
            SiteRes.strings.site_contact_security_description.desc(),
            SiteRes.strings.site_contact_security_action.desc(),
            SECURITY_EMAIL,
            listOf(
                SiteRes.strings.site_contact_security_topic_vulnerabilities.desc(),
                SiteRes.strings.site_contact_security_topic_breaches.desc(),
            ),
        ),
    )

    val companyDetails = listOf(
        CompanyDetail(
            SiteRes.strings.site_contact_company_name_label.desc(),
            listOf(
                CompanyDetailLine(SiteRes.strings.site_contact_company_name.desc()),
                CompanyDetailLine(SiteRes.strings.site_contact_company_name_alternate.desc()),
            ),
        ),
        CompanyDetail(
            SiteRes.strings.site_contact_company_code_label.desc(),
            listOf(CompanyDetailLine(COMPANY_CODE.desc())),
        ),
        CompanyDetail(
            SiteRes.strings.site_contact_company_address_label.desc(),
            listOf(CompanyDetailLine(SiteRes.strings.site_contact_company_address.desc())),
        ),
        CompanyDetail(
            SiteRes.strings.site_contact_company_contacts_label.desc(),
            listOf(
                CompanyDetailLine(COMPANY_PHONE.desc(), phoneLink()),
                CompanyDetailLine(COMPANY_EMAIL.desc(), "mailto:$COMPANY_EMAIL"),
            ),
        ),
    )

    private fun phoneLink(): String {
        val number = COMPANY_PHONE.filterNot { it.isWhitespace() }
        return "tel:$number"
    }
}
