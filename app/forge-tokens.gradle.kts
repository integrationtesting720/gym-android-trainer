
// Generate Kotlin from the canonical CSS token block. Unsupported values fail the build.
val forgeCss = rootProject.file("../forge-theme/forge-theme.css")
val forgeOutput = layout.buildDirectory.dir("generated/forge/kotlin")
val forgeResources = layout.buildDirectory.dir("generated/forge/res")
val generateForgeTokens by tasks.registering {
    inputs.file(forgeCss)
    outputs.dir(forgeOutput)
    outputs.dir(forgeResources)
    doLast {
        val css = forgeCss.readText().replace(Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL), "")
        val root = Regex(":root\\s*\\{([^}]+)}").find(css)?.groupValues?.get(1)
            ?: error("FORGE CSS is missing its :root token block")
        val tokens = Regex("--([a-z0-9-]+)\\s*:\\s*([^;]+);").findAll(root)
            .associate { it.groupValues[1] to it.groupValues[2].trim() }
        fun resolve(key: String, visited: Set<String> = emptySet()): String {
            check(key !in visited) { "Circular FORGE token: $key" }
            val value = tokens[key] ?: error("Missing FORGE token --$key")
            val alias = Regex("var\\(--([a-z0-9-]+)\\)").matchEntire(value)
            return if (alias == null) value else resolve(alias.groupValues[1], visited + key)
        }
        fun color(key: String): String {
            val hex = resolve(key).removePrefix("#")
            check(hex.matches(Regex("[0-9a-fA-F]{3}|[0-9a-fA-F]{6}"))) {
                "Unsupported color for --$key: ${resolve(key)}"
            }
            val full = if (hex.length == 3) hex.map { "$it$it" }.joinToString("") else hex
            return "0xFF${full.uppercase()}L"
        }
        fun number(key: String, unit: String): String {
            val value = resolve(key)
            val match = Regex("(-?[0-9]+(?:\\.[0-9]+)?)" + Regex.escape(unit)).matchEntire(value)
                ?: error("Unsupported --$key: $value (expected $unit)")
            return match.groupValues[1] + "f"
        }
        val colors = listOf("red-500", "red-600", "red-700", "red-300", "accent", "accent-fill", "on-accent",
            "bg", "bg-raised", "surface", "surface-2", "line", "line-strong", "text", "text-muted",
            "success", "warning", "danger")
        val sizes = listOf("fs-hero", "fs-h1", "fs-h2", "fs-h3", "fs-body", "fs-sm", "fs-xs",
            "s1", "s2", "s3", "s4", "s5", "s6", "gutter", "r-btn", "r-sm", "r-md", "r-lg", "r-pill")
        val gradient = resolve("gradient-primary")
        val gradientMatch = Regex("linear-gradient\\(90deg,\\s*var\\(--([a-z0-9-]+)\\),\\s*var\\(--([a-z0-9-]+)\\)\\)").matchEntire(gradient)
            ?: error("Unsupported --gradient-primary: $gradient")
        fun duration(key: String): String {
            val value = resolve(key)
            val match = Regex("([0-9]*\\.?[0-9]+)(ms|s)\\s+ease").matchEntire(value)
                ?: error("Unsupported animation duration --$key: $value")
            return (match.groupValues[1].toDouble() * if (match.groupValues[2] == "s") 1000 else 1).toInt().toString()
        }
        val glow = resolve("shadow-glow")
        val glowMatch = Regex("0\\s+([0-9]+)px\\s+([0-9]+)px\\s+rgba\\(([0-9]+),\\s*([0-9]+),\\s*([0-9]+),\\s*([0-9]*\\.?[0-9]+)\\)").matchEntire(glow)
            ?: error("Unsupported --shadow-glow: $glow")
        val glowChannels = (3..5).map { index ->
            glowMatch.groupValues[index].toInt().also { check(it in 0..255) { "Invalid glow color: $glow" } }
        }
        val glowAlpha = glowMatch.groupValues[6].toFloat().also { check(it in 0f..1f) { "Invalid glow opacity: $glow" } }
        val glowColor = "0x%02X%02X%02X%02XL".format((glowAlpha * 255).toInt(), glowChannels[0], glowChannels[1], glowChannels[2])
        val source = buildString {
            appendLine("package com.gymmis.trainer")
            appendLine("internal object ForgeTokens {")
            appendLine("    val colors = mapOf(")
            colors.forEach { appendLine("        \"$it\" to ${color(it)},") }
            appendLine("    )")
            appendLine("    val sizes = mapOf(")
            sizes.forEach { appendLine("        \"$it\" to ${number(it, "px")},") }
            appendLine("    )")
            appendLine("    val gradientStart = ${color(gradientMatch.groupValues[1])}")
            appendLine("    val gradientEnd = ${color(gradientMatch.groupValues[2])}")
            appendLine("    val glowColor = $glowColor")
            appendLine("    const val glowOffset = ${glowMatch.groupValues[1]}f")
            appendLine("    const val glowBlur = ${glowMatch.groupValues[2]}f")
            appendLine("    const val skew = ${number("skew", "deg")}")
            appendLine("    const val fastMillis = ${duration("fast")}")
            appendLine("    const val mediumMillis = ${duration("med")}")
            appendLine("}")
        }
        val file = forgeOutput.get().file("com/gymmis/trainer/ForgeTokens.kt").asFile
        file.parentFile.mkdirs()
        file.writeText(source)
        val resource = forgeResources.get().file("values/forge_colors.xml").asFile
        resource.parentFile.mkdirs()
        val resourceColors = mapOf("bg" to "bg", "raised" to "bg-raised", "fill" to "accent-fill", "text" to "on-accent")
        resource.writeText(buildString {
            appendLine("<resources>")
            resourceColors.forEach { (name, token) ->
                appendLine("    <color name=\"forge_$name\">#${color(token).removePrefix("0xFF").removeSuffix("L")}</color>")
            }
            appendLine("</resources>")
        })
    }
}

