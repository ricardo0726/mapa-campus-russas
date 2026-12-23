package com.ricardocarvalho.mapacampusrussas.data.local

import java.text.Normalizer

private val accents = Regex("""\p{M}+""")

internal actual fun String.normalized(): String =
    Normalizer.normalize(lowercase(), Normalizer.Form.NFD).replace(accents, "")
