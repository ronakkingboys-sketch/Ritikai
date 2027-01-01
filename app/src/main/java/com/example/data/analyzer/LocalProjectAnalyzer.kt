package com.example.data.analyzer

import com.example.data.model.AuditIssue
import com.example.data.model.CodeAnalysisResult
import com.example.data.model.DiagnosticCategory
import com.example.data.model.Severity

object LocalProjectAnalyzer {

    private data class Rule(
        val id: String,
        val category: DiagnosticCategory,
        val severity: Severity,
        val titleEn: String,
        val titleHi: String,
        val descEn: String,
        val descHi: String,
        val regex: Regex,
        val fixTransform: (String) -> String
    )

    private val lineRules = listOf(
        // SECURITY
        Rule(
            id = "SEC-001",
            category = DiagnosticCategory.SECURITY,
            severity = Severity.CRITICAL,
            titleEn = "Hardcoded API key or secret detected",
            titleHi = "Code में hardcoded API key या secret मिला",
            descEn = "Secrets embedded in source code can be extracted from APKs. Move keys to BuildConfig or server-side configuration.",
            descHi = "Source code में लिखी API key APK से निकाली जा सकती है। इसे BuildConfig या secure backend में रखें।",
            regex = Regex("""(AIza[0-9A-Za-z_\-]{10,}|sk-[0-9A-Za-z_\-]{12,}|(api_?key|secret|password|auth_?token)\s*=\s*"[^"]{6,}")""", RegexOption.IGNORE_CASE),
            fixTransform = { line ->
                if (line.contains("=")) {
                    val left = line.substringBefore("=")
                    "$left= BuildConfig.SECURE_API_KEY"
                } else {
                    "// Removed secret -> read from BuildConfig"
                }
            }
        ),
        Rule(
            id = "SEC-002",
            category = DiagnosticCategory.SECURITY,
            severity = Severity.HIGH,
            titleEn = "Insecure cleartext HTTP endpoint",
            titleHi = "असुरक्षित cleartext HTTP URL मिला",
            descEn = "Unencrypted HTTP traffic exposes data to MITM interception. Always use HTTPS.",
            descHi = "बिना encryption के HTTP डेटा को interception के खतरे में डालता है। हमेशा HTTPS इस्तेमाल करें।",
            regex = Regex("""http://(?!schemas\.android\.com|www\.w3\.org|localhost|127\.0\.0\.1)[^\s"'<>]+""", RegexOption.IGNORE_CASE),
            fixTransform = { line -> line.replace("http://", "https://", ignoreCase = true) }
        ),
        Rule(
            id = "SEC-003",
            category = DiagnosticCategory.SECURITY,
            severity = Severity.CRITICAL,
            titleEn = "Cleartext traffic explicitly allowed",
            titleHi = "Manifest में cleartext traffic चालू है",
            descEn = "usesCleartextTraffic=\"true\" permits unencrypted HTTP across the entire app.",
            descHi = "usesCleartextTraffic=\"true\" पूरे ऐप में असुरक्षित HTTP traffic की अनुमति देता है।",
            regex = Regex("""android:usesCleartextTraffic\s*=\s*"true""""),
            fixTransform = { line -> line.replace("\"true\"", "\"false\"") }
        ),
        Rule(
            id = "SEC-004",
            category = DiagnosticCategory.SECURITY,
            severity = Severity.CRITICAL,
            titleEn = "Debuggable flag enabled in Manifest",
            titleHi = "Manifest में debuggable=\"true\" सेट है",
            descEn = "Shipping android:debuggable=\"true\" allows attackers to attach debuggers and inspect app memory.",
            descHi = "Release build में android:debuggable=\"true\" रखना गंभीर सुरक्षा जोखिम है।",
            regex = Regex("""android:debuggable\s*=\s*"true""""),
            fixTransform = { line -> line.replace("\"true\"", "\"false\"") }
        ),
        Rule(
            id = "SEC-005",
            category = DiagnosticCategory.SECURITY,
            severity = Severity.HIGH,
            titleEn = "Broad storage permission declared",
            titleHi = "अनावश्यक broad storage permission मिली",
            descEn = "Google Play restricts broad storage permissions. Use Android Photo Picker or SAF (OpenDocument) instead.",
            descHi = "Google Play policy के अनुसार broad storage permissions से बचें; Photo Picker या SAF इस्तेमाल करें।",
            regex = Regex("""android\.permission\.(READ_EXTERNAL_STORAGE|WRITE_EXTERNAL_STORAGE|READ_MEDIA_IMAGES|READ_MEDIA_VIDEO)"""),
            fixTransform = { "<!-- Removed broad storage permission; use PickVisualMedia / OpenDocument -->" }
        ),
        Rule(
            id = "SEC-006",
            category = DiagnosticCategory.SECURITY,
            severity = Severity.HIGH,
            titleEn = "Component exported without permission guard",
            titleHi = "Exported component पर permission guard नहीं है",
            descEn = "Exported activities or receivers can be invoked by external apps unless protected with android:permission.",
            descHi = "android:exported=\"true\" वाले component को दूसरा ऐप खोल सकता है। ज़रूरत न हो तो false करें।",
            regex = Regex("""android:exported\s*=\s*"true""""),
            fixTransform = { line -> line.replace("\"true\"", "\"false\"") }
        ),
        Rule(
            id = "SEC-007",
            category = DiagnosticCategory.SECURITY,
            severity = Severity.WARN,
            titleEn = "WebView JavaScript enabled",
            titleHi = "WebView में JavaScript enabled है",
            descEn = "Verify trusted origins and disable file access when enabling JavaScript in WebView to prevent XSS.",
            descHi = "XSS रोकने के लिए WebView में केवल trusted origins पर ही JavaScript चलाएं।",
            regex = Regex("""javaScriptEnabled\s*=\s*true"""),
            fixTransform = { line -> "$line // Verify trusted HTTPS origin & disable allowFileAccess" }
        ),

        // DEPENDENCIES
        Rule(
            id = "DEP-001",
            category = DiagnosticCategory.DEPENDENCIES,
            severity = Severity.HIGH,
            titleEn = "Deprecated kotlin-android-extensions plugin",
            titleHi = "Deprecated kotlin-android-extensions plugin मिला",
            descEn = "This plugin was removed in Kotlin 1.8+. Migrate to ViewBinding or Jetpack Compose.",
            descHi = "यह plugin Kotlin 1.8+ में हटा दिया गया है। Jetpack Compose या ViewBinding इस्तेमाल करें।",
            regex = Regex("""kotlin-android-extensions"""),
            fixTransform = { "// Migrate to Jetpack Compose or ViewBinding" }
        ),
        Rule(
            id = "DEP-002",
            category = DiagnosticCategory.DEPENDENCIES,
            severity = Severity.WARN,
            titleEn = "Legacy kapt annotation processor",
            titleHi = "पुराना kapt processor मिला — KSP इस्तेमाल करें",
            descEn = "KSP runs significantly faster than kapt and works cleanly with modern Kotlin and AGP versions.",
            descHi = "KSP, kapt से काफी तेज़ है और आधुनिक Kotlin / Room के साथ बेहतर काम करता है।",
            regex = Regex("""\b(id\("kotlin-kapt"\)|kapt\s*\()"""),
            fixTransform = { line ->
                line.replace("id(\"kotlin-kapt\")", "alias(libs.plugins.google.devtools.ksp)")
                    .replace("kapt(", "ksp(")
            }
        ),
        Rule(
            id = "DEP-003",
            category = DiagnosticCategory.DEPENDENCIES,
            severity = Severity.CRITICAL,
            titleEn = "Deprecated jcenter() repository",
            titleHi = "बंद हो चुका jcenter() repository मिला",
            descEn = "JCenter is shut down and breaks reproducible builds. Replace it with mavenCentral().",
            descHi = "JCenter बंद हो चुका है और build फेल कर सकता है। इसे mavenCentral() से बदलें।",
            regex = Regex("""jcenter\s*\(\s*\)"""),
            fixTransform = { line -> line.replace("jcenter()", "mavenCentral()") }
        ),
        Rule(
            id = "DEP-004",
            category = DiagnosticCategory.DEPENDENCIES,
            severity = Severity.WARN,
            titleEn = "Outdated minSdk below Android 7.0 (API 24)",
            titleHi = "minSdk 24 से कम है",
            descEn = "Modern Jetpack Compose and Firebase libraries expect minSdk 24 or higher.",
            descHi = "आधुनिक Jetpack Compose और libraries के लिए minSdk = 24 अनुशंसित है।",
            regex = Regex("""minSdk\s*=?\s*(1[0-9]|2[0-3])\b"""),
            fixTransform = { line -> line.replace(Regex("""(1[0-9]|2[0-3])"""), "24") }
        ),

        // BUILD & KOTLIN ERRORS
        Rule(
            id = "BLD-001",
            category = DiagnosticCategory.BUILD,
            severity = Severity.HIGH,
            titleEn = "Unsafe non-null assertion (!!)",
            titleHi = "Unsafe non-null assertion (!!) मिला",
            descEn = "Using !! risks a runtime NullPointerException crash. Prefer safe calls (?.) or Elvis (?:).",
            descHi = "!! से runtime NullPointerException crash हो सकता है। Safe call (?.) या ?: का उपयोग करें।",
            regex = Regex("""[A-Za-z0-9_)\]]!!"""),
            fixTransform = { line -> line.replace("!!", " ?: return") }
        ),
        Rule(
            id = "BLD-002",
            category = DiagnosticCategory.BUILD,
            severity = Severity.HIGH,
            titleEn = "GlobalScope coroutine leak risk",
            titleHi = "GlobalScope.launch से memory leak का खतरा",
            descEn = "GlobalScope outlives screens and cancels poorly. Use viewModelScope or lifecycleScope.",
            descHi = "GlobalScope screen बंद होने के बाद भी चलता रहता है। viewModelScope इस्तेमाल करें।",
            regex = Regex("""\bGlobalScope\.(launch|async)\b"""),
            fixTransform = { line -> line.replace("GlobalScope.", "viewModelScope.") }
        ),
        Rule(
            id = "BLD-003",
            category = DiagnosticCategory.BUILD,
            severity = Severity.WARN,
            titleEn = "Blocking runBlocking call detected",
            titleHi = "runBlocking कॉल मिला (UI freeze जोखिम)",
            descEn = "runBlocking can freeze the main thread and cause ANRs. Use suspend functions instead.",
            descHi = "runBlocking main thread को ब्लॉक कर सकता है। इसकी जगह suspend function उपयोग करें।",
            regex = Regex("""\brunBlocking\s*\{"""),
            fixTransform = { line -> line.replace("runBlocking {", "coroutineScope {") }
        ),
        Rule(
            id = "BLD-004",
            category = DiagnosticCategory.BUILD,
            severity = Severity.WARN,
            titleEn = "Unfinished TODO() throws NotImplementedError",
            titleHi = "अधूरा TODO() runtime crash करेगा",
            descEn = "Calling TODO(...) crashes with NotImplementedError when executed by a user.",
            descHi = "TODO(...) रन होने पर ऐप को NotImplementedError से क्रैश कर देता है।",
            regex = Regex("""\bTODO\s*\("""),
            fixTransform = { line -> line.replace(Regex("""TODO\s*\([^)]*\)"""), "/* Implement action handler */") }
        ),

        // HEALTH & ACCESSIBILITY
        Rule(
            id = "HLT-001",
            category = DiagnosticCategory.HEALTH,
            severity = Severity.WARN,
            titleEn = "Missing accessibility contentDescription",
            titleHi = "Image/Icon में contentDescription null है",
            descEn = "Interactive or meaningful images need a descriptive contentDescription for TalkBack users.",
            descHi = "TalkBack accessibility के लिए meaningful images को सही contentDescription दें।",
            regex = Regex("""contentDescription\s*=\s*null"""),
            fixTransform = { line -> line.replace("contentDescription = null", "contentDescription = stringResource(R.string.cd_icon)") }
        ),
        Rule(
            id = "HLT-002",
            category = DiagnosticCategory.HEALTH,
            severity = Severity.INFO,
            titleEn = "Debug println() left in code",
            titleHi = "Code में println() debug statement मिला",
            descEn = "Prefer structured Android logging guarded by BuildConfig.DEBUG instead of raw println().",
            descHi = "Production code में println() की जगह BuildConfig.DEBUG guarded Log उपयोग करें।",
            regex = Regex("""\bprintln\s*\("""),
            fixTransform = { line -> line.replace("println(", "Log.d(TAG, ") }
        )
    )

    fun analyze(fileName: String, sourceCode: String): CodeAnalysisResult {
        val trimmed = sourceCode.trim()
        if (trimmed.isEmpty()) {
            return CodeAnalysisResult(healthScore = 100, linesScanned = 0, issues = emptyList())
        }

        val lines = sourceCode.lines()
        val issues = mutableListOf<AuditIssue>()

        lines.forEachIndexed { index, rawLine ->
            val lineNum = index + 1
            val line = rawLine.trim()
            if (line.isEmpty()) return@forEachIndexed

            for (rule in lineRules) {
                if (rule.regex.containsMatchIn(line)) {
                    issues.add(
                        AuditIssue(
                            ruleId = rule.id,
                            category = rule.category,
                            severity = rule.severity,
                            titleEn = rule.titleEn,
                            titleHi = rule.titleHi,
                            descriptionEn = rule.descEn,
                            descriptionHi = rule.descHi,
                            lineNumber = lineNum,
                            snippet = line.take(120),
                            beforeFix = line,
                            afterFix = rule.fixTransform(line)
                        )
                    )
                }
            }
        }

        // Empty catch block check across lines
        val emptyCatchRegex = Regex("""catch\s*\([^)]+\)\s*\{\s*\}""", RegexOption.MULTILINE)
        emptyCatchRegex.findAll(sourceCode).forEach { match ->
            val lineNum = sourceCode.substring(0, match.range.first).count { it == '\n' } + 1
            issues.add(
                AuditIssue(
                    ruleId = "HLT-003",
                    category = DiagnosticCategory.HEALTH,
                    severity = Severity.HIGH,
                    titleEn = "Swallowed exception in empty catch block",
                    titleHi = "खाली catch block exception छुपा रहा है",
                    descriptionEn = "Silent catch blocks hide production bugs. Log the error and surface actionable UI state.",
                    descriptionHi = "खाली catch block bugs छुपा देता है। Error को log करें और UI को सूचना दें।",
                    lineNumber = lineNum,
                    snippet = match.value.replace('\n', ' ').take(120),
                    beforeFix = match.value.trim(),
                    afterFix = "catch (e: Exception) {\n    Log.e(TAG, \"Operation failed\", e)\n    _uiState.value = UiState.Error(e.localizedMessage ?: \"Error\")\n}"
                )
            )
        }

        // Missing Gradle dependency inference when Kotlin imports exist without declaration block
        val isKotlinFile = fileName.endsWith(".kt", ignoreCase = true) || sourceCode.contains("import ")
        if (isKotlinFile && !sourceCode.contains("dependencies {")) {
            val missingHints = listOf(
                Triple("import retrofit2.", "implementation(libs.retrofit)", "Retrofit"),
                Triple("import androidx.room.", "implementation(libs.androidx.room.runtime)\nksp(libs.androidx.room.compiler)", "Room Database"),
                Triple("import kotlinx.coroutines.", "implementation(libs.kotlinx.coroutines.android)", "Kotlin Coroutines"),
                Triple("import coil.", "implementation(libs.coil.compose)", "Coil Image Loader")
            )
            missingHints.forEachIndexed { idx, (imp, dep, label) ->
                val hitLineIdx = lines.indexOfFirst { it.contains(imp) }
                if (hitLineIdx >= 0) {
                    issues.add(
                        AuditIssue(
                            ruleId = "DEP-10$idx",
                            category = DiagnosticCategory.DEPENDENCIES,
                            severity = Severity.INFO,
                            titleEn = "Verify $label dependency in Gradle",
                            titleHi = "Gradle में $label dependency verify करें",
                            descriptionEn = "$label is imported here. Confirm it is declared in app/build.gradle.kts and libs.versions.toml.",
                            descriptionHi = "यहाँ $label import किया गया है। सुनिश्चित करें कि यह app/build.gradle.kts में मौजूद है।",
                            lineNumber = hitLineIdx + 1,
                            snippet = lines[hitLineIdx].trim(),
                            beforeFix = "// Verify in app/build.gradle.kts",
                            afterFix = dep
                        )
                    )
                }
            }
        }

        // Unbalanced braces check (real build error!)
        val openBraces = sourceCode.count { it == '{' }
        val closeBraces = sourceCode.count { it == '}' }
        if (openBraces != closeBraces) {
            issues.add(
                AuditIssue(
                    ruleId = "BLD-099",
                    category = DiagnosticCategory.BUILD,
                    severity = Severity.CRITICAL,
                    titleEn = "Unmatched curly braces ({$openBraces vs }$closeBraces)",
                    titleHi = "Curly braces असंतुलित हैं ({$openBraces बनाम }$closeBraces)",
                    descriptionEn = "Syntax error: closing brace count does not match opening braces. Gradle compilation will fail.",
                    descriptionHi = "Syntax error: '{' और '}' की संख्या बराबर नहीं है। Build फेल होगा।",
                    lineNumber = lines.size,
                    snippet = "Open '{': $openBraces  |  Close '}': $closeBraces",
                    beforeFix = "// Missing ${kotlin.math.abs(openBraces - closeBraces)} brace(s)",
                    afterFix = if (openBraces > closeBraces) "}" .repeat(openBraces - closeBraces) else "// Remove extra '}'"
                )
            )
        }

        val sorted = issues.sortedWith(
            compareBy<AuditIssue> { it.severity.sortOrder }.thenBy { it.lineNumber }
        )

        val score = computeHealthScore(sorted)
        return CodeAnalysisResult(
            healthScore = score,
            linesScanned = lines.size,
            issues = sorted
        )
    }

    fun computeHealthScore(issues: List<AuditIssue>): Int {
        val activePenalty = issues.filterNot { it.isResolved }.sumOf { it.severity.penalty }
        return (100 - activePenalty).coerceIn(0, 100)
    }
}
