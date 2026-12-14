package com.mashiverse.utils.helpers.image

fun ByteArray.replaceColors(
    body: String,
    eyes: String,
    hair: String
): ByteArray = String(this, Charsets.UTF_8)
    .replace(
        Regex("""#00ff00|#0f0\b|\blime\b|rgb\s*\(\s*0\s*,\s*255\s*,\s*0\s*\)""", RegexOption.IGNORE_CASE),
        body
    ).replace(
        Regex("""#ffff00|#ff0\b|\byellow\b|rgb\s*\(\s*255\s*,\s*255\s*,\s*0\s*\)""", RegexOption.IGNORE_CASE),
        eyes
    ).replace(
        Regex("""#0000ff|#00f\b|\bblue\b|rgb\s*\(\s*0\s*,\s*0\s*,\s*255\s*\)""", RegexOption.IGNORE_CASE),
        hair
    )
    .trim()
    .replace("\n", "")
    .toByteArray(Charsets.UTF_8)