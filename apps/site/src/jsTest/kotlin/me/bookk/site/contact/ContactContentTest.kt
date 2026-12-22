package me.bookk.site.contact

import dev.icerock.moko.resources.desc.desc
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.site.resources.SiteRes
import kotlin.test.Test
import kotlin.test.assertEquals

class ContactContentTest {

    @Test
    fun `lists the name, the registration number, the address and the contacts of the company`() =
        runUnitTest {
            given()
            val expected = listOf(
                SiteRes.strings.site_contact_company_name_label.desc(),
                SiteRes.strings.site_contact_company_code_label.desc(),
                SiteRes.strings.site_contact_company_address_label.desc(),
                SiteRes.strings.site_contact_company_contacts_label.desc(),
            )

            whenn()
            val labels = ContactContent.companyDetails.map { it.label }

            then()
            assertEquals(expected, labels)
        }

    @Test
    fun `shows the company name in the page language and in its other spelling`() = runUnitTest {
        given()
        val expected = listOf(
            SiteRes.strings.site_contact_company_name.desc(),
            SiteRes.strings.site_contact_company_name_alternate.desc(),
        )

        whenn()
        val name = ContactContent.companyDetails[0].lines

        then()
        assertEquals(expected, name.map { it.text })
        assertEquals(listOf(null, null), name.map { it.link })
    }

    @Test
    fun `shows the registration number and the address as plain text`() = runUnitTest {
        given()
        val address = SiteRes.strings.site_contact_company_address.desc()

        whenn()
        val lines = ContactContent.companyDetails
            .subList(1, 3)
            .flatMap { it.lines }

        then()
        assertEquals(listOf("46113892".desc(), address), lines.map { it.text })
        assertEquals(listOf(null, null), lines.map { it.link })
    }

    @Test
    fun `links the company phone without its spaces and the company email`() = runUnitTest {
        given()
        val expected = listOf(
            "+380 73 059 70 41".desc() to "tel:+380730597041",
            "contact@bookkme.com".desc() to "mailto:contact@bookkme.com",
        )

        whenn()
        val contacts = ContactContent.companyDetails[3].lines

        then()
        assertEquals(expected, contacts.map { it.text to it.link })
    }
}
