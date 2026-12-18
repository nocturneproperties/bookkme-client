package build_src.licenses

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LicenseTextsTest {
    @Test
    fun `recognises the apache licence`() {
        val text = "                                 Apache License\n" +
            "                           Version 2.0, January 2004\n" +
            "TERMS AND CONDITIONS FOR USE"

        assertEquals("Apache-2.0", LicenseTexts.spdxId(text))
    }

    @Test
    fun `recognises the mit licence`() {
        val text = "Copyright (c) 2014 Someone\n\nPermission is hereby granted, free of charge, " +
            "to any person obtaining a copy"

        assertEquals("MIT", LicenseTexts.spdxId(text))
    }

    @Test
    fun `recognises the three clause bsd licence by its endorsement clause`() {
        val text = "Redistribution and use in source and binary forms, with or without\n" +
            "modification, are permitted.\n * Neither the name of the ZETETIC LLC nor the\n" +
            "names of its contributors may be used to endorse or promote products"

        assertEquals("BSD-3-Clause", LicenseTexts.spdxId(text))
    }

    @Test
    fun `recognises the two clause bsd licence`() {
        val text = "Redistribution and use in source and binary forms, with or without " +
            "modification, are permitted provided that the following conditions are met"

        assertEquals("BSD-2-Clause", LicenseTexts.spdxId(text))
    }

    @Test
    fun `recognises the zlib licence`() {
        val text = "This software is provided 'as-is', without any express or\n" +
            "implied warranty."

        assertEquals("Zlib", LicenseTexts.spdxId(text))
    }

    @Test
    fun `recognises the isc licence`() {
        val text = "Permission to use, copy, modify, and/or distribute this software for any\n" +
            "purpose with or without fee is hereby granted"

        assertEquals("ISC", LicenseTexts.spdxId(text))
    }

    @Test
    fun `does not guess an unknown licence`() {
        assertNull(LicenseTexts.spdxId("All rights reserved."))
    }

    @Test
    fun `reads the copyright lines of a licence`() {
        val text = "## Community Edition Open Source License\n\n" +
            "Copyright (c) 2025, ZETETIC LLC\nAll rights reserved.\n\n" +
            " * Copyright 2008 Google Inc.\n" +
            "copyright notice, this list of conditions and the following disclaimer.\n" +
            "Copyright [yyyy] [name of copyright owner]\n" +
            "Copyright (c) <year> <copyright holders>\n" +
            "Copyright (c) 2025, ZETETIC LLC\n"

        assertEquals(
            listOf("Copyright (c) 2025, ZETETIC LLC", "Copyright 2008 Google Inc."),
            LicenseTexts.copyrightLines(text),
        )
    }

    @Test
    fun `links the spdx text of a licence id`() {
        assertEquals(
            "https://spdx.org/licenses/BSD-3-Clause.html",
            LicenseTexts.spdxUrl("BSD-3-Clause"),
        )
    }

    @Test
    fun `links no text for a licence expression`() {
        assertNull(LicenseTexts.spdxUrl("(MIT OR Apache-2.0)"))
    }

    @Test
    fun `links no text for a licence of one package`() {
        assertNull(LicenseTexts.spdxUrl("LicenseRef-odd"))
    }
}
